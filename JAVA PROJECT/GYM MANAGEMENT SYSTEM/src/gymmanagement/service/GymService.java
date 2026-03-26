package gymmanagement.service;

import gymmanagement.db.DBConnection;
import gymmanagement.model.Admin;
import gymmanagement.model.AdminLoginLogEntry;
import gymmanagement.model.AdminLoginResult;
import gymmanagement.model.AttendanceEntry;
import gymmanagement.model.AttendanceSummary;
import gymmanagement.model.DietMeal;
import gymmanagement.model.EquipmentItem;
import gymmanagement.model.KitchenItem;
import gymmanagement.model.Member;
import gymmanagement.model.MemberListRow;
import gymmanagement.model.MemberRecord;
import gymmanagement.model.Membership;
import gymmanagement.model.PaymentRecord;
import gymmanagement.model.ProgressEntry;
import gymmanagement.model.RecipeSuggestion;
import gymmanagement.model.ReportPreview;
import gymmanagement.model.RevenueMonth;
import gymmanagement.model.TrainerProfile;
import gymmanagement.model.WorkoutPlan;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public class GymService {
    private final Map<String, MemberRecord> members = new LinkedHashMap<>();
    private final Map<String, String> memberTrainerAssignments = new LinkedHashMap<>();
    private final Map<String, String> memberPasswordHashes = new LinkedHashMap<>();
    private final List<DietMeal> dietMeals = new ArrayList<>();
    private final List<WorkoutPlan> workoutPlans = new ArrayList<>();
    private final List<EquipmentItem> equipmentItems = new ArrayList<>();
    private final List<TrainerProfile> trainers = new ArrayList<>();
    private final List<KitchenItem> kitchenItems = new ArrayList<>();
    private final Map<String, Admin> admins = new LinkedHashMap<>();
    private final List<AdminLoginLogEntry> adminLoginLog = new ArrayList<>();
    private final Map<String, ProgressEntry> progressEntries = new LinkedHashMap<>();
    private final Map<String, List<RecipeSuggestion>> savedMeals = new LinkedHashMap<>();
    private final List<AttendanceEntry> attendanceEntries = new ArrayList<>();
    private final List<PaymentRecord> paymentRecords = new ArrayList<>();
    private final boolean databaseBacked;
    private String databaseStatusMessage = "Database connection not checked.";

    public GymService() {
        databaseBacked = loadDatabaseState();
        if (!databaseBacked) {
            seedData();
        }
        ensureEquipmentCatalog();
    }

    public MemberRecord login(String memberId, String password) {
        String normalizedId = normalizeMemberId(memberId);
        MemberRecord record = members.get(normalizedId);
        if (record == null) {
            return null;
        }
        String hash = memberPasswordHashes.get(normalizedId);
        if (hash != null && !hash.isEmpty()) {
            return hash.equals(md5(password)) ? record : null;
        }
        return Objects.equals(record.getMember().getPassword(), password) ? record : null;
    }

    public boolean isDatabaseBacked() {
        return databaseBacked;
    }

    public String getDatabaseStatusMessage() {
        return databaseStatusMessage;
    }

    public AdminLoginResult loginAdmin(String username, String password, String accessCode) {
        String normalizedUsername = username == null ? "" : username.trim().toUpperCase(Locale.ENGLISH);
        Admin admin = admins.get(normalizedUsername);
        LocalDateTime now = LocalDateTime.now();

        if (admin == null) {
            recordAdminAttempt(normalizedUsername, "UNKNOWN_USER", now);
            return new AdminLoginResult(false, "Invalid admin credentials.", 0, null);
        }

        if (admin.getLockedUntil() != null && now.isBefore(admin.getLockedUntil())) {
            long secondsRemaining = ChronoUnit.SECONDS.between(now, admin.getLockedUntil());
            recordAdminAttempt(normalizedUsername, "LOCKED", now);
            return new AdminLoginResult(false, "Admin login locked.", Math.max(1, secondsRemaining), null);
        }

        boolean validPassword = md5(password).equals(admin.getPasswordHash());
        boolean validCode = Objects.equals(admin.getAccessCode(), accessCode == null ? "" : accessCode.trim());
        if (validPassword && validCode) {
            admin.setLoginAttempts(0);
            admin.setLockedUntil(null);
            persistAdminState(admin);
            recordAdminAttempt(normalizedUsername, "SUCCESS", now);
            return new AdminLoginResult(true, "Admin login successful.", 0, admin);
        }

        int attempts = admin.getLoginAttempts() + 1;
        admin.setLoginAttempts(attempts);
        if (attempts >= 3) {
            admin.setLoginAttempts(0);
            admin.setLockedUntil(now.plusSeconds(30));
            persistAdminState(admin);
            recordAdminAttempt(normalizedUsername, "LOCKED_30S", now);
            return new AdminLoginResult(false, "Too many wrong attempts.", 30, null);
        }

        persistAdminState(admin);
        recordAdminAttempt(normalizedUsername, "FAILED", now);
        return new AdminLoginResult(false, "Invalid password or access code. Attempts left: " + (3 - attempts), 0, null);
    }

    public MemberRecord registerMember(String fullName, int age, String gender, String phone, String email, String address,
                                       String password, String membershipType, String trainingType, String fitnessGoal) {
        if (!databaseBacked) {
            return registerMemberLocal(fullName, age, gender, phone, email, address, password, membershipType, trainingType, fitnessGoal);
        }

        String memberId;
        LocalDate start = LocalDate.now();
        LocalDate expiry = calculateExpiryDate(start, membershipType);
        double amount = calculateAmount(membershipType, trainingType);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            memberId = generateMemberId(connection);

            try (PreparedStatement memberStatement = connection.prepareStatement(
                    "INSERT INTO members (member_id, full_name, age, gender, phone, email, address, password_hash, fitness_goal) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                memberStatement.setString(1, memberId);
                memberStatement.setString(2, fullName);
                memberStatement.setInt(3, age);
                memberStatement.setString(4, gender);
                memberStatement.setString(5, phone);
                memberStatement.setString(6, email);
                memberStatement.setString(7, address);
                memberStatement.setString(8, md5(password));
                memberStatement.setString(9, fitnessGoal);
                memberStatement.executeUpdate();
            }

            insertMembership(connection, memberId, membershipType, trainingType, amount, start, expiry, "Active");
            upsertTrainerAssignment(connection, memberId, defaultTrainerName());
            upsertProgressRow(connection, memberId, 78.0, 24.3, 4, 18);
            insertPayment(connection, memberId, amount, start, "UPI", "Paid");
            connection.commit();
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to register member in database.", ex);
        }

        refreshDatabaseState();
        return members.get(memberId);
    }

    public MemberRecord addOrUpdateMember(String existingMemberId, String fullName, int age, String gender, String phone, String email, String address,
                                          String password, String membershipType, String trainingType, String fitnessGoal, String trainerName) {
        if (!databaseBacked) {
            return addOrUpdateMemberLocal(existingMemberId, fullName, age, gender, phone, email, address, password, membershipType, trainingType, fitnessGoal, trainerName);
        }

        String memberId = existingMemberId == null || existingMemberId.trim().isEmpty() ? null : normalizeMemberId(existingMemberId);
        MemberRecord current = memberId == null ? null : members.get(memberId);
        LocalDate startDate = current == null ? LocalDate.now() : current.getMembership().getStartDate();
        LocalDate expiryDate;
        if (current == null) {
            expiryDate = calculateExpiryDate(startDate, membershipType);
        } else if (!current.getMembership().getMembershipType().equalsIgnoreCase(membershipType)) {
            expiryDate = calculateExpiryDate(LocalDate.now(), membershipType);
            startDate = LocalDate.now();
        } else {
            expiryDate = current.getMembership().getExpiryDate();
        }
        String passwordHash = (password == null || password.trim().isEmpty())
                ? memberPasswordHashes.getOrDefault(memberId, md5("member123"))
                : md5(password.trim());

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            if (memberId == null) {
                memberId = generateMemberId(connection);
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO members (member_id, full_name, age, gender, phone, email, address, password_hash, fitness_goal) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    statement.setString(1, memberId);
                    statement.setString(2, fullName);
                    statement.setInt(3, age);
                    statement.setString(4, gender);
                    statement.setString(5, phone);
                    statement.setString(6, email);
                    statement.setString(7, address);
                    statement.setString(8, passwordHash);
                    statement.setString(9, fitnessGoal);
                    statement.executeUpdate();
                }
            } else {
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE members SET full_name = ?, age = ?, gender = ?, phone = ?, email = ?, address = ?, password_hash = ?, fitness_goal = ? WHERE member_id = ?")) {
                    statement.setString(1, fullName);
                    statement.setInt(2, age);
                    statement.setString(3, gender);
                    statement.setString(4, phone);
                    statement.setString(5, email);
                    statement.setString(6, address);
                    statement.setString(7, passwordHash);
                    statement.setString(8, fitnessGoal);
                    statement.setString(9, memberId);
                    statement.executeUpdate();
                }
            }

            upsertMembershipRow(connection, memberId, membershipType, trainingType, calculateAmount(membershipType, trainingType), startDate, expiryDate, "Active");
            upsertTrainerAssignment(connection, memberId, trainerName);
            if (!progressEntries.containsKey(memberId)) {
                upsertProgressRow(connection, memberId, 76.0, 23.8, 0, 10);
            }
            connection.commit();
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to save member in database.", ex);
        }

        refreshDatabaseState();
        return members.get(memberId);
    }

    public void renewMembership(String memberId, String membershipType, String trainingType) {
        String normalizedId = normalizeMemberId(memberId);
        if (!databaseBacked) {
            renewMembershipLocal(normalizedId, membershipType, trainingType);
            return;
        }

        MemberRecord current = members.get(normalizedId);
        LocalDate newStart = LocalDate.now();
        LocalDate newExpiry;
        if (current != null && current.getMembership().getExpiryDate().isAfter(newStart)) {
            newExpiry = calculateExpiryDate(current.getMembership().getExpiryDate(), membershipType);
        } else {
            newExpiry = calculateExpiryDate(newStart, membershipType);
        }
        double amount = calculateAmount(membershipType, trainingType);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            upsertMembershipRow(connection, normalizedId, membershipType, trainingType, amount, newStart, newExpiry, "Active");
            insertPayment(connection, normalizedId, amount, newStart, "Card", "Paid");
            connection.commit();
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to renew membership.", ex);
        }

        refreshDatabaseState();
    }

    public void deleteMember(String memberId) {
        String normalizedId = normalizeMemberId(memberId);
        if (!databaseBacked) {
            deleteMemberLocal(normalizedId);
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            deleteByMemberId(connection, "generated_meals", normalizedId);
            deleteByMemberId(connection, "attendance", normalizedId);
            deleteByMemberId(connection, "progress", normalizedId);
            deleteByMemberId(connection, "member_trainers", normalizedId);
            deleteByMemberId(connection, "payments", normalizedId);
            deleteByMemberId(connection, "memberships", normalizedId);
            deleteByMemberId(connection, "members", normalizedId);
            connection.commit();
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to delete member.", ex);
        }

        refreshDatabaseState();
    }

    public double calculateAmount(String membershipType, String trainingType) {
        if ("Yearly".equalsIgnoreCase(membershipType) && "Personal Trainer".equalsIgnoreCase(trainingType)) {
            return 32000;
        }
        if ("Yearly".equalsIgnoreCase(membershipType)) {
            return 18000;
        }
        if ("Personal Trainer".equalsIgnoreCase(trainingType)) {
            return 3500;
        }
        return 1800;
    }

    public List<DietMeal> getDietMealsForGoal(String goal) {
        String normalizedGoal = normalizeGoal(goal);
        return dietMeals.stream()
                .filter(meal -> normalizeGoal(meal.getGoal()).equals(normalizedGoal))
                .collect(Collectors.toList());
    }

    public List<String> getGoals() {
        List<String> goals = dietMeals.stream()
                .map(DietMeal::getGoal)
                .map(this::normalizeGoal)
                .distinct()
                .collect(Collectors.toCollection(ArrayList::new));

        members.values().stream()
                .map(record -> normalizeGoal(record.getMember().getFitnessGoal()))
                .filter(goal -> !goals.contains(goal))
                .forEach(goals::add);
        return goals;
    }

    public List<WorkoutPlan> getWorkoutPlans() {
        return new ArrayList<>(workoutPlans);
    }

    public List<EquipmentItem> getEquipmentItems() {
        return new ArrayList<>(equipmentItems);
    }

    public List<TrainerProfile> getTrainers() {
        return new ArrayList<>(trainers);
    }

    public List<String> getTrainerNames() {
        return trainers.stream().map(TrainerProfile::getName).collect(Collectors.toList());
    }

    public ProgressEntry getProgress(String memberId) {
        return progressEntries.getOrDefault(normalizeMemberId(memberId), new ProgressEntry(0, 0, 0, 0));
    }

    /**
     * Computes BMI from weight (kg) and height (cm), updates in-memory progress and persists when using the database.
     */
    public void updateMemberBmi(String memberId, double weightKg, double heightCm) {
        if (weightKg <= 0 || heightCm <= 0) {
            throw new IllegalArgumentException("Weight and height must be positive numbers.");
        }
        String id = normalizeMemberId(memberId);
        double heightM = heightCm / 100.0;
        double bmi = weightKg / (heightM * heightM);
        ProgressEntry current = progressEntries.getOrDefault(id, new ProgressEntry(0, 0, 0, 0));
        ProgressEntry updated = new ProgressEntry(weightKg, bmi, current.getAttendanceCount(), current.getGoalProgressPercent());
        progressEntries.put(id, updated);
        if (!databaseBacked) {
            return;
        }
        try (Connection connection = DBConnection.getConnection()) {
            upsertProgressRow(connection, id, weightKg, bmi, updated.getAttendanceCount(), updated.getGoalProgressPercent());
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to save BMI to database.", ex);
        }
    }

    public List<KitchenItem> getKitchenItems() {
        return new ArrayList<>(kitchenItems);
    }

    public MemberRecord getDefaultMemberRecord() {
        return members.values().stream().findFirst().orElse(null);
    }

    public long getAdminLockSecondsRemaining(String username) {
        if (username == null) {
            return 0;
        }
        Admin admin = admins.get(username.trim().toUpperCase(Locale.ENGLISH));
        if (admin == null || admin.getLockedUntil() == null) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now();
        if (!now.isBefore(admin.getLockedUntil())) {
            admin.setLockedUntil(null);
            persistAdminState(admin);
            return 0;
        }
        return Math.max(1, ChronoUnit.SECONDS.between(now, admin.getLockedUntil()));
    }

    public List<AdminLoginLogEntry> getAdminLoginLog() {
        return new ArrayList<>(adminLoginLog);
    }

    public List<MemberListRow> getMemberRows() {
        List<MemberListRow> rows = new ArrayList<>();
        for (MemberRecord record : members.values()) {
            long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), record.getMembership().getExpiryDate());
            rows.add(new MemberListRow(record, memberTrainerAssignments.getOrDefault(record.getMember().getMemberId(), "Unassigned"), daysRemaining));
        }
        rows.sort(Comparator.comparing(MemberListRow::getMemberId));
        return rows;
    }

    public String getAssignedTrainer(String memberId) {
        return memberTrainerAssignments.getOrDefault(normalizeMemberId(memberId), "Unassigned");
    }

    public void markAttendance(String memberId, LocalDate date, String status, LocalTime checkIn, LocalTime checkOut) {
        String normalizedId = normalizeMemberId(memberId);
        if (!databaseBacked) {
            attendanceEntries.removeIf(entry -> normalizedId.equals(entry.getMemberId()) && date.equals(entry.getDate()));
            attendanceEntries.add(new AttendanceEntry(normalizedId, date, status, checkIn, checkOut));
            updateAttendanceProgressLocal(normalizedId);
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement delete = connection.prepareStatement(
                    "DELETE FROM attendance WHERE member_id = ? AND attendance_date = ?")) {
                delete.setString(1, normalizedId);
                delete.setDate(2, Date.valueOf(date));
                delete.executeUpdate();
            }
            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO attendance (member_id, attendance_date, status, check_in, check_out) VALUES (?, ?, ?, ?, ?)")) {
                insert.setString(1, normalizedId);
                insert.setDate(2, Date.valueOf(date));
                insert.setString(3, status);
                if (checkIn == null) {
                    insert.setNull(4, java.sql.Types.TIME);
                } else {
                    insert.setTime(4, java.sql.Time.valueOf(checkIn));
                }
                if (checkOut == null) {
                    insert.setNull(5, java.sql.Types.TIME);
                } else {
                    insert.setTime(5, java.sql.Time.valueOf(checkOut));
                }
                insert.executeUpdate();
            }
            syncAttendanceProgress(connection, normalizedId);
            connection.commit();
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to mark attendance.", ex);
        }

        refreshDatabaseState();
    }

    public List<AttendanceEntry> getAttendanceForMember(String memberId) {
        String normalizedId = normalizeMemberId(memberId);
        return attendanceEntries.stream()
                .filter(entry -> normalizedId.equals(entry.getMemberId()))
                .sorted(Comparator.comparing(AttendanceEntry::getDate))
                .collect(Collectors.toList());
    }

    public List<AttendanceEntry> getAttendanceForMonth(String memberId, YearMonth month) {
        return getAttendanceForMember(memberId).stream()
                .filter(entry -> YearMonth.from(entry.getDate()).equals(month))
                .collect(Collectors.toList());
    }

    public List<AttendanceSummary> getAttendanceSummaries() {
        List<AttendanceSummary> summaries = new ArrayList<>();
        for (MemberListRow row : getMemberRows()) {
            List<AttendanceEntry> entries = getAttendanceForMember(row.getMemberId());
            int total = entries.size();
            int present = (int) entries.stream().filter(entry -> "Present".equalsIgnoreCase(entry.getStatus())).count();
            int absent = (int) entries.stream().filter(entry -> "Absent".equalsIgnoreCase(entry.getStatus())).count();
            double rate = total == 0 ? 0 : (present * 100.0) / total;
            summaries.add(new AttendanceSummary(row.getMemberId(), row.getName(), total, present, absent, rate));
        }
        return summaries;
    }

    public RecipeSuggestion generateRecipe(String planType, String fitnessGoal, List<KitchenItem> selectedItems) {
        if (selectedItems.isEmpty()) {
            return null;
        }
        String normalizedGoal = normalizeGoal(fitnessGoal);
        KitchenItem primaryProtein = pickByCategory(selectedItems, "Protein");
        KitchenItem primaryCarb = pickByCategory(selectedItems, "Carb");
        KitchenItem primaryVeg = pickByCategory(selectedItems, "Vegetable");
        KitchenItem fruit = pickByCategory(selectedItems, "Fruit");
        KitchenItem fatSource = pickByCategory(selectedItems, "Fat");

        int proteinPortion = normalizedGoal.equals("Fat Loss") ? 120 : 150;
        int carbPortion = normalizedGoal.equals("Fat Loss") ? 70 : normalizedGoal.equals("Strength") ? 140 : 100;
        int vegPortion = 80;
        int fruitPortion = "Breakfast".equalsIgnoreCase(planType) || "Snacks".equalsIgnoreCase(planType) ? 100 : 60;
        int fatPortion = normalizedGoal.equals("Fat Loss") ? 12 : 18;

        int calories = 0;
        int protein = 0;
        int carbs = 0;
        int fats = 0;
        List<String> ingredients = new ArrayList<>();
        for (KitchenItem item : selectedItems) {
            int portion = recommendedPortion(item, proteinPortion, carbPortion, vegPortion, fruitPortion, fatPortion);
            calories += scaledValue(item.getCaloriesPer100g(), portion);
            protein += scaledValue(item.getProtein(), portion);
            carbs += scaledValue(item.getCarbs(), portion);
            fats += scaledValue(item.getFats(), portion);
            ingredients.add(item.getName() + " - " + portion + "g");
        }

        String mealName = buildRecipeName(planType, normalizedGoal, primaryProtein, primaryCarb, primaryVeg, fruit);
        List<String> steps = buildRecipeSteps(planType, normalizedGoal, primaryProtein, primaryCarb, primaryVeg, fruit, fatSource, selectedItems);
        return new RecipeSuggestion(mealName, ingredients, steps, calories, protein, carbs, fats);
    }

    public void saveGeneratedMeal(String memberId, RecipeSuggestion recipe) {
        String normalizedId = normalizeMemberId(memberId);
        savedMeals.computeIfAbsent(normalizedId, key -> new ArrayList<>()).add(recipe);
        if (!databaseBacked) {
            return;
        }

        MemberRecord record = members.get(normalizedId);
        String goal = record == null ? "Maintenance" : record.getMember().getFitnessGoal();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO generated_meals (member_id, meal_name, goal, ingredients, steps, calories, protein_g, carbs_g, fats_g) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, normalizedId);
            statement.setString(2, recipe.getMealName());
            statement.setString(3, goal);
            statement.setString(4, String.join("\n", recipe.getIngredients()));
            statement.setString(5, String.join("\n", recipe.getSteps()));
            statement.setInt(6, recipe.getCalories());
            statement.setInt(7, recipe.getProtein());
            statement.setInt(8, recipe.getCarbs());
            statement.setInt(9, recipe.getFats());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to save generated meal.", ex);
        }
    }

    public List<RecipeSuggestion> getSavedMeals(String memberId) {
        return savedMeals.getOrDefault(normalizeMemberId(memberId), new ArrayList<>());
    }

    public List<PaymentRecord> getPaymentRecords() {
        return new ArrayList<>(paymentRecords);
    }

    public List<PaymentRecord> getPaymentRecords(String planFilter) {
        if (planFilter == null || "All".equalsIgnoreCase(planFilter)) {
            return getPaymentRecords();
        }
        return paymentRecords.stream()
                .filter(record -> record.getMembershipType().equalsIgnoreCase(planFilter))
                .collect(Collectors.toList());
    }

    public List<RevenueMonth> getMonthlyRevenue() {
        Map<YearMonth, Double> totals = new LinkedHashMap<>();
        YearMonth start = YearMonth.now().minusMonths(5);
        for (int i = 0; i < 6; i++) {
            totals.put(start.plusMonths(i), 0.0);
        }
        for (PaymentRecord record : paymentRecords) {
            YearMonth month = YearMonth.from(record.getPaymentDate());
            if (totals.containsKey(month)) {
                totals.put(month, totals.get(month) + record.getAmount());
            }
        }
        List<RevenueMonth> rows = new ArrayList<>();
        for (Map.Entry<YearMonth, Double> entry : totals.entrySet()) {
            rows.add(new RevenueMonth(entry.getKey().getMonth().name().substring(0, 3), entry.getValue()));
        }
        return rows;
    }

    public Map<String, Double> getRevenueByPlanType() {
        Map<String, Double> totals = new LinkedHashMap<>();
        totals.put("Monthly", 0.0);
        totals.put("Yearly", 0.0);
        for (PaymentRecord record : paymentRecords) {
            totals.put(record.getMembershipType(), totals.getOrDefault(record.getMembershipType(), 0.0) + record.getAmount());
        }
        return totals;
    }

    public ReportPreview buildReport(String reportType) {
        if ("Members".equalsIgnoreCase(reportType)) {
            List<List<String>> rows = getMemberRows().stream()
                    .map(row -> Arrays.asList(row.getMemberId(), row.getName(), row.getPlan(), row.getTrainerAssigned(), String.valueOf(row.getDaysRemaining()), row.getStatus()))
                    .collect(Collectors.toList());
            return new ReportPreview("Members Report", Arrays.asList("ID", "Name", "Plan", "Trainer", "Days Remaining", "Status"), rows);
        }
        if ("Attendance".equalsIgnoreCase(reportType)) {
            List<List<String>> rows = getAttendanceSummaries().stream()
                    .map(row -> Arrays.asList(row.getMemberId(), row.getMemberName(), String.valueOf(row.getTotalDays()),
                            String.valueOf(row.getPresentCount()), String.valueOf(row.getAbsentCount()),
                            String.format(Locale.ENGLISH, "%.1f%%", row.getAttendanceRate())))
                    .collect(Collectors.toList());
            return new ReportPreview("Attendance Report", Arrays.asList("ID", "Member", "Total Days", "Present", "Absent", "Rate"), rows);
        }
        if ("Revenue".equalsIgnoreCase(reportType)) {
            List<List<String>> rows = getPaymentRecords().stream()
                    .map(row -> Arrays.asList(row.getPaymentDate().toString(), row.getMemberName(), row.getMembershipType(),
                            row.getTrainingType(), String.format(Locale.ENGLISH, "%.0f", row.getAmount()), row.getStatus()))
                    .collect(Collectors.toList());
            return new ReportPreview("Revenue Report", Arrays.asList("Date", "Member", "Plan", "Training", "Amount", "Status"), rows);
        }
        List<List<String>> equipmentRows = getEquipmentItems().stream()
                .map(row -> Arrays.asList(row.getEquipmentId(), row.getName(), row.getCategory(),
                        String.valueOf(row.getQuantityAvailable()), row.getConditionLabel()))
                .collect(Collectors.toList());
        return new ReportPreview("Equipment Report", Arrays.asList("ID", "Name", "Category", "Available", "Condition"), equipmentRows);
    }

    public ReportPreview buildPerformanceReport(String memberId) {
        String normalizedId = normalizeMemberId(memberId);
        MemberRecord record = members.get(normalizedId);
        if (record == null) {
            return new ReportPreview("Member Performance Report", Collections.singletonList("Message"),
                    Collections.singletonList(Collections.singletonList("Member not found.")));
        }
        ProgressEntry progress = getProgress(normalizedId);
        AttendanceSummary attendance = getAttendanceSummaries().stream()
                .filter(summary -> normalizedId.equals(summary.getMemberId()))
                .findFirst()
                .orElse(new AttendanceSummary(normalizedId, record.getMember().getFullName(), 0, 0, 0, 0));
        List<RecipeSuggestion> recipes = getSavedMeals(normalizedId);
        List<List<String>> rows = new ArrayList<>();
        rows.add(Arrays.asList("Member ID", normalizedId));
        rows.add(Arrays.asList("Name", record.getMember().getFullName()));
        rows.add(Arrays.asList("Goal", record.getMember().getFitnessGoal()));
        rows.add(Arrays.asList("Trainer", getAssignedTrainer(normalizedId)));
        rows.add(Arrays.asList("Weight", String.format(Locale.ENGLISH, "%.1f kg", progress.getWeightKg())));
        rows.add(Arrays.asList("BMI", String.format(Locale.ENGLISH, "%.1f", progress.getBmi())));
        rows.add(Arrays.asList("Goal Progress", progress.getGoalProgressPercent() + "%"));
        rows.add(Arrays.asList("Attendance Rate", String.format(Locale.ENGLISH, "%.1f%%", attendance.getAttendanceRate())));
        rows.add(Arrays.asList("Saved AI Recipes", String.valueOf(recipes.size())));
        return new ReportPreview("Member Performance Report", Arrays.asList("Metric", "Value"), rows);
    }

    private boolean loadDatabaseState() {
        clearData();
        try (Connection connection = DBConnection.getConnection()) {
            loadTrainers(connection);
            loadMembers(connection);
            loadDietMeals(connection);
            loadWorkoutPlans(connection);
            loadEquipment(connection);
            loadKitchenItems(connection);
            loadAdmins(connection);
            loadAdminLoginLog(connection);
            loadProgress(connection);
            loadSavedMeals(connection);
            loadAttendance(connection);
            loadPayments(connection);
            databaseStatusMessage = "Connected to MySQL database.";
            return true;
        } catch (SQLException ex) {
            clearData();
            databaseStatusMessage = "MySQL connection failed: " + ex.getMessage();
            return false;
        }
    }

    private void refreshDatabaseState() {
        if (databaseBacked) {
            loadDatabaseState();
        }
    }

    private void clearData() {
        members.clear();
        memberTrainerAssignments.clear();
        memberPasswordHashes.clear();
        dietMeals.clear();
        workoutPlans.clear();
        equipmentItems.clear();
        trainers.clear();
        kitchenItems.clear();
        admins.clear();
        adminLoginLog.clear();
        progressEntries.clear();
        savedMeals.clear();
        attendanceEntries.clear();
        paymentRecords.clear();
    }

    private void loadMembers(Connection connection) throws SQLException {
        String sql = "SELECT m.member_id, m.full_name, m.age, m.gender, m.phone, m.email, m.address, m.password_hash, m.fitness_goal, " +
                "ms.membership_type, ms.training_type, ms.amount, ms.start_date, ms.expiry_date, ms.status, " +
                "COALESCE(t.name, 'Unassigned') AS trainer_name " +
                "FROM members m " +
                "LEFT JOIN memberships ms ON ms.id = (SELECT MAX(m2.id) FROM memberships m2 WHERE m2.member_id = m.member_id) " +
                "LEFT JOIN member_trainers mt ON mt.id = (SELECT MAX(mt2.id) FROM member_trainers mt2 WHERE mt2.member_id = m.member_id) " +
                "LEFT JOIN trainers t ON t.id = mt.trainer_id " +
                "ORDER BY m.member_id";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String memberId = resultSet.getString("member_id");
                Member member = new Member(
                        memberId,
                        resultSet.getString("full_name"),
                        resultSet.getInt("age"),
                        resultSet.getString("gender"),
                        resultSet.getString("phone"),
                        resultSet.getString("email"),
                        resultSet.getString("address"),
                        "",
                        resultSet.getString("fitness_goal")
                );
                Membership membership = new Membership(
                        defaultString(resultSet.getString("membership_type"), "Monthly"),
                        defaultString(resultSet.getString("training_type"), "Common Gym"),
                        resultSet.getDouble("amount"),
                        toLocalDate(resultSet.getDate("start_date"), LocalDate.now()),
                        toLocalDate(resultSet.getDate("expiry_date"), LocalDate.now().plusMonths(1)),
                        defaultString(resultSet.getString("status"), "Active")
                );
                members.put(memberId, new MemberRecord(member, membership));
                memberTrainerAssignments.put(memberId, resultSet.getString("trainer_name"));
                memberPasswordHashes.put(memberId, resultSet.getString("password_hash"));
            }
        }
    }

    private void loadTrainers(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT name, specialization, availability, experience_years, bio FROM trainers ORDER BY name");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                trainers.add(new TrainerProfile(
                        resultSet.getString("name"),
                        resultSet.getString("specialization"),
                        resultSet.getString("availability"),
                        resultSet.getInt("experience_years"),
                        resultSet.getString("bio")
                ));
            }
        }
    }

    private void loadDietMeals(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT goal, meal_type, meal_name, calories, protein_g, carbs_g, fats_g, notes FROM diet_plans ORDER BY goal, meal_type, meal_name");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                dietMeals.add(new DietMeal(
                        resultSet.getString("goal"),
                        resultSet.getString("meal_type"),
                        resultSet.getString("meal_name"),
                        resultSet.getInt("calories"),
                        resultSet.getInt("protein_g"),
                        resultSet.getInt("carbs_g"),
                        resultSet.getInt("fats_g"),
                        resultSet.getString("notes")
                ));
            }
        }
    }

    private void loadWorkoutPlans(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT day_name, focus_area, exercises, sets_reps, rest_time FROM workout_plans ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                workoutPlans.add(new WorkoutPlan(
                        resultSet.getString("day_name"),
                        resultSet.getString("focus_area"),
                        resultSet.getString("exercises"),
                        resultSet.getString("sets_reps"),
                        resultSet.getString("rest_time")
                ));
            }
        }
    }

    private void loadEquipment(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT equipment_id, name, category, quantity_available, condition_label FROM equipment ORDER BY equipment_id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                equipmentItems.add(new EquipmentItem(
                        resultSet.getString("equipment_id"),
                        resultSet.getString("name"),
                        resultSet.getString("category"),
                        resultSet.getInt("quantity_available"),
                        resultSet.getString("condition_label")
                ));
            }
        }
    }

    private void loadKitchenItems(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT name, category, calories_per_100g, protein_g, carbs_g, fats_g FROM kitchen_items ORDER BY name");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                kitchenItems.add(new KitchenItem(
                        resultSet.getString("name"),
                        resultSet.getString("category"),
                        resultSet.getInt("calories_per_100g"),
                        resultSet.getInt("protein_g"),
                        resultSet.getInt("carbs_g"),
                        resultSet.getInt("fats_g")
                ));
            }
        }
    }

    private void loadAdmins(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT username, password_hash, access_code, role, login_attempts, locked_until FROM admins ORDER BY username");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Admin admin = new Admin(
                        resultSet.getString("username"),
                        resultSet.getString("password_hash"),
                        resultSet.getString("access_code"),
                        resultSet.getString("role")
                );
                admin.setLoginAttempts(resultSet.getInt("login_attempts"));
                Timestamp lockedUntil = resultSet.getTimestamp("locked_until");
                admin.setLockedUntil(lockedUntil == null ? null : lockedUntil.toLocalDateTime());
                admins.put(admin.getUsername(), admin);
            }
        }
    }

    private void loadAdminLoginLog(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT username, status, attempted_at FROM admin_login_log ORDER BY attempted_at DESC");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Timestamp attemptedAt = resultSet.getTimestamp("attempted_at");
                adminLoginLog.add(new AdminLoginLogEntry(
                        resultSet.getString("username"),
                        resultSet.getString("status"),
                        attemptedAt == null ? LocalDateTime.now() : attemptedAt.toLocalDateTime()
                ));
            }
        }
    }

    private void loadProgress(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT member_id, weight_kg, bmi, attendance_count, goal_progress_percent FROM progress ORDER BY member_id, entry_date, id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                progressEntries.put(resultSet.getString("member_id"),
                        new ProgressEntry(
                                resultSet.getDouble("weight_kg"),
                                resultSet.getDouble("bmi"),
                                resultSet.getInt("attendance_count"),
                                resultSet.getInt("goal_progress_percent")
                        ));
            }
        }
    }

    private void loadSavedMeals(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT member_id, meal_name, ingredients, steps, calories, protein_g, carbs_g, fats_g FROM generated_meals ORDER BY member_id, created_at");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                savedMeals.computeIfAbsent(resultSet.getString("member_id"), key -> new ArrayList<>()).add(
                        new RecipeSuggestion(
                                resultSet.getString("meal_name"),
                                splitStoredText(resultSet.getString("ingredients")),
                                splitStoredText(resultSet.getString("steps")),
                                resultSet.getInt("calories"),
                                resultSet.getInt("protein_g"),
                                resultSet.getInt("carbs_g"),
                                resultSet.getInt("fats_g")
                        )
                );
            }
        }
    }

    private void loadAttendance(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT member_id, attendance_date, status, check_in, check_out FROM attendance ORDER BY member_id, attendance_date");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                java.sql.Time checkIn = resultSet.getTime("check_in");
                java.sql.Time checkOut = resultSet.getTime("check_out");
                attendanceEntries.add(new AttendanceEntry(
                        resultSet.getString("member_id"),
                        resultSet.getDate("attendance_date").toLocalDate(),
                        resultSet.getString("status"),
                        checkIn == null ? null : checkIn.toLocalTime(),
                        checkOut == null ? null : checkOut.toLocalTime()
                ));
            }
        }
    }

    private void loadPayments(Connection connection) throws SQLException {
        String sql = "SELECT p.id, p.member_id, p.amount, p.payment_date, p.payment_method, p.status, m.full_name, " +
                "COALESCE(ms.membership_type, 'Monthly') AS membership_type, COALESCE(ms.training_type, 'Common Gym') AS training_type " +
                "FROM payments p " +
                "JOIN members m ON m.member_id = p.member_id " +
                "LEFT JOIN memberships ms ON ms.id = (SELECT MAX(m2.id) FROM memberships m2 WHERE m2.member_id = p.member_id) " +
                "ORDER BY p.payment_date";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                paymentRecords.add(new PaymentRecord(
                        String.format(Locale.ENGLISH, "PAY-%04d", resultSet.getInt("id")),
                        resultSet.getString("member_id"),
                        resultSet.getString("full_name"),
                        resultSet.getString("membership_type"),
                        resultSet.getString("training_type"),
                        resultSet.getDouble("amount"),
                        resultSet.getDate("payment_date").toLocalDate(),
                        resultSet.getString("payment_method"),
                        resultSet.getString("status")
                ));
            }
        }
    }

    private void persistAdminState(Admin admin) {
        if (!databaseBacked) {
            return;
        }
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE admins SET login_attempts = ?, locked_until = ? WHERE username = ?")) {
            statement.setInt(1, admin.getLoginAttempts());
            if (admin.getLockedUntil() == null) {
                statement.setNull(2, java.sql.Types.TIMESTAMP);
            } else {
                statement.setTimestamp(2, Timestamp.valueOf(admin.getLockedUntil()));
            }
            statement.setString(3, admin.getUsername());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to update admin state.", ex);
        }
    }

    private void recordAdminAttempt(String username, String status, LocalDateTime attemptedAt) {
        adminLoginLog.add(0, new AdminLoginLogEntry(username, status, attemptedAt));
        if (!databaseBacked || !admins.containsKey(username)) {
            return;
        }
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO admin_login_log (username, status, attempted_at) VALUES (?, ?, ?)")) {
            statement.setString(1, username);
            statement.setString(2, status);
            statement.setTimestamp(3, Timestamp.valueOf(attemptedAt));
            statement.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    private void upsertMembershipRow(Connection connection, String memberId, String membershipType, String trainingType,
                                     double amount, LocalDate startDate, LocalDate expiryDate, String status) throws SQLException {
        Integer membershipId = null;
        try (PreparedStatement select = connection.prepareStatement(
                "SELECT id FROM memberships WHERE member_id = ? ORDER BY id DESC LIMIT 1")) {
            select.setString(1, memberId);
            try (ResultSet resultSet = select.executeQuery()) {
                if (resultSet.next()) {
                    membershipId = resultSet.getInt("id");
                }
            }
        }
        if (membershipId == null) {
            insertMembership(connection, memberId, membershipType, trainingType, amount, startDate, expiryDate, status);
            return;
        }
        try (PreparedStatement update = connection.prepareStatement(
                "UPDATE memberships SET membership_type = ?, training_type = ?, amount = ?, start_date = ?, expiry_date = ?, status = ? WHERE id = ?")) {
            update.setString(1, membershipType);
            update.setString(2, trainingType);
            update.setDouble(3, amount);
            update.setDate(4, Date.valueOf(startDate));
            update.setDate(5, Date.valueOf(expiryDate));
            update.setString(6, status);
            update.setInt(7, membershipId);
            update.executeUpdate();
        }
    }

    private void insertMembership(Connection connection, String memberId, String membershipType, String trainingType,
                                  double amount, LocalDate startDate, LocalDate expiryDate, String status) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO memberships (member_id, membership_type, training_type, amount, start_date, expiry_date, status) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, memberId);
            statement.setString(2, membershipType);
            statement.setString(3, trainingType);
            statement.setDouble(4, amount);
            statement.setDate(5, Date.valueOf(startDate));
            statement.setDate(6, Date.valueOf(expiryDate));
            statement.setString(7, status);
            statement.executeUpdate();
        }
    }

    private void upsertTrainerAssignment(Connection connection, String memberId, String trainerName) throws SQLException {
        int trainerId = resolveTrainerId(connection, trainerName == null || trainerName.trim().isEmpty() ? defaultTrainerName() : trainerName.trim());
        Integer assignmentId = null;
        try (PreparedStatement select = connection.prepareStatement(
                "SELECT id FROM member_trainers WHERE member_id = ? ORDER BY id DESC LIMIT 1")) {
            select.setString(1, memberId);
            try (ResultSet resultSet = select.executeQuery()) {
                if (resultSet.next()) {
                    assignmentId = resultSet.getInt("id");
                }
            }
        }
        if (assignmentId == null) {
            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO member_trainers (member_id, trainer_id) VALUES (?, ?)")) {
                insert.setString(1, memberId);
                insert.setInt(2, trainerId);
                insert.executeUpdate();
            }
        } else {
            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE member_trainers SET trainer_id = ? WHERE id = ?")) {
                update.setInt(1, trainerId);
                update.setInt(2, assignmentId);
                update.executeUpdate();
            }
        }
    }

    private int resolveTrainerId(Connection connection, String trainerName) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT id FROM trainers WHERE name = ? LIMIT 1")) {
            statement.setString(1, trainerName);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("id");
                }
            }
        }
        try (PreparedStatement statement = connection.prepareStatement("SELECT id FROM trainers ORDER BY id LIMIT 1");
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt("id");
            }
        }
        throw new IllegalStateException("No trainers available in database.");
    }

    private void upsertProgressRow(Connection connection, String memberId, double weightKg, double bmi, int attendanceCount, int goalProgressPercent) throws SQLException {
        Integer progressId = null;
        try (PreparedStatement select = connection.prepareStatement(
                "SELECT id FROM progress WHERE member_id = ? ORDER BY entry_date DESC, id DESC LIMIT 1")) {
            select.setString(1, memberId);
            try (ResultSet resultSet = select.executeQuery()) {
                if (resultSet.next()) {
                    progressId = resultSet.getInt("id");
                }
            }
        }
        if (progressId == null) {
            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO progress (member_id, entry_date, weight_kg, bmi, attendance_count, goal_progress_percent) VALUES (?, ?, ?, ?, ?, ?)")) {
                insert.setString(1, memberId);
                insert.setDate(2, Date.valueOf(LocalDate.now()));
                insert.setDouble(3, weightKg);
                insert.setDouble(4, bmi);
                insert.setInt(5, attendanceCount);
                insert.setInt(6, goalProgressPercent);
                insert.executeUpdate();
            }
        } else {
            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE progress SET entry_date = ?, weight_kg = ?, bmi = ?, attendance_count = ?, goal_progress_percent = ? WHERE id = ?")) {
                update.setDate(1, Date.valueOf(LocalDate.now()));
                update.setDouble(2, weightKg);
                update.setDouble(3, bmi);
                update.setInt(4, attendanceCount);
                update.setInt(5, goalProgressPercent);
                update.setInt(6, progressId);
                update.executeUpdate();
            }
        }
    }

    private void insertPayment(Connection connection, String memberId, double amount, LocalDate paymentDate, String method, String status) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO payments (member_id, amount, payment_date, payment_method, status) VALUES (?, ?, ?, ?, ?)")) {
            statement.setString(1, memberId);
            statement.setDouble(2, amount);
            statement.setDate(3, Date.valueOf(paymentDate));
            statement.setString(4, method);
            statement.setString(5, status);
            statement.executeUpdate();
        }
    }

    private void deleteByMemberId(Connection connection, String tableName, String memberId) throws SQLException {
        String sql = "DELETE FROM " + tableName + " WHERE member_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, memberId);
            statement.executeUpdate();
        }
    }

    private void syncAttendanceProgress(Connection connection, String memberId) throws SQLException {
        ProgressEntry current = progressEntries.getOrDefault(memberId, new ProgressEntry(0, 0, 0, 0));
        int present = 0;
        int total = 0;
        try (PreparedStatement statement = connection.prepareStatement("SELECT status FROM attendance WHERE member_id = ?")) {
            statement.setString(1, memberId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    total++;
                    if ("Present".equalsIgnoreCase(resultSet.getString("status"))) {
                        present++;
                    }
                }
            }
        }
        int rate = total == 0 ? current.getGoalProgressPercent() : (int) Math.round((present * 100.0) / total);
        upsertProgressRow(connection, memberId, current.getWeightKg(), current.getBmi(), present, rate);
    }

    private LocalDate calculateExpiryDate(LocalDate startDate, String membershipType) {
        return "Yearly".equalsIgnoreCase(membershipType) ? startDate.plusYears(1) : startDate.plusMonths(1);
    }

    private String generateMemberId(Connection connection) throws SQLException {
        int maxId = 1000;
        try (PreparedStatement statement = connection.prepareStatement("SELECT MAX(CAST(member_id AS UNSIGNED)) AS max_id FROM members");
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                maxId = Math.max(maxId, resultSet.getInt("max_id"));
            }
        }
        return String.valueOf(maxId + 1);
    }

    private List<String> splitStoredText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(value.split("\\R"))
                .map(String::trim)
                .filter(part -> !part.isEmpty())
                .collect(Collectors.toList());
    }

    private LocalDate toLocalDate(Date date, LocalDate fallback) {
        return date == null ? fallback : date.toLocalDate();
    }

    private String defaultString(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private MemberRecord registerMemberLocal(String fullName, int age, String gender, String phone, String email, String address,
                                             String password, String membershipType, String trainingType, String fitnessGoal) {
        String memberId = generateLocalMemberId();
        LocalDate start = LocalDate.now();
        LocalDate expiry = calculateExpiryDate(start, membershipType);
        double amount = calculateAmount(membershipType, trainingType);
        Member member = new Member(memberId, fullName, age, gender, phone, email, address, password, fitnessGoal);
        Membership membership = new Membership(membershipType, trainingType, amount, start, expiry, "Active");
        MemberRecord record = new MemberRecord(member, membership);
        members.put(memberId, record);
        memberTrainerAssignments.put(memberId, defaultTrainerName());
        memberPasswordHashes.put(memberId, md5(password));
        progressEntries.put(memberId, new ProgressEntry(78.0, 24.3, 4, 18));
        addPaymentForMemberLocal(record, start, amount, "UPI", "Paid");
        return record;
    }

    private MemberRecord addOrUpdateMemberLocal(String existingMemberId, String fullName, int age, String gender, String phone, String email, String address,
                                                String password, String membershipType, String trainingType, String fitnessGoal, String trainerName) {
        String memberId = existingMemberId == null || existingMemberId.trim().isEmpty() ? generateLocalMemberId() : normalizeMemberId(existingMemberId);
        MemberRecord current = members.get(memberId);
        LocalDate startDate = current == null ? LocalDate.now() : current.getMembership().getStartDate();
        LocalDate expiryDate;
        if (current == null) {
            expiryDate = calculateExpiryDate(startDate, membershipType);
        } else if (!current.getMembership().getMembershipType().equalsIgnoreCase(membershipType)) {
            expiryDate = calculateExpiryDate(LocalDate.now(), membershipType);
            startDate = LocalDate.now();
        } else {
            expiryDate = current.getMembership().getExpiryDate();
        }
        String actualPassword = (password == null || password.trim().isEmpty()) && current != null ? current.getMember().getPassword() : password;
        Member member = new Member(memberId, fullName, age, gender, phone, email, address, actualPassword, fitnessGoal);
        Membership membership = new Membership(membershipType, trainingType, calculateAmount(membershipType, trainingType), startDate, expiryDate, "Active");
        MemberRecord updated = new MemberRecord(member, membership);
        members.put(memberId, updated);
        memberTrainerAssignments.put(memberId, trainerName == null || trainerName.trim().isEmpty() ? defaultTrainerName() : trainerName.trim());
        memberPasswordHashes.put(memberId, md5(actualPassword));
        if (!progressEntries.containsKey(memberId)) {
            progressEntries.put(memberId, new ProgressEntry(76.0, 23.8, 0, 10));
        }
        return updated;
    }

    private void renewMembershipLocal(String memberId, String membershipType, String trainingType) {
        MemberRecord current = members.get(memberId);
        if (current == null) {
            return;
        }
        LocalDate newStart = LocalDate.now();
        LocalDate newExpiry;
        if (current.getMembership().getExpiryDate().isAfter(newStart)) {
            newExpiry = calculateExpiryDate(current.getMembership().getExpiryDate(), membershipType);
        } else {
            newExpiry = calculateExpiryDate(newStart, membershipType);
        }
        Membership renewed = new Membership(membershipType, trainingType, calculateAmount(membershipType, trainingType), newStart, newExpiry, "Active");
        members.put(memberId, new MemberRecord(current.getMember(), renewed));
        addPaymentForMemberLocal(members.get(memberId), newStart, renewed.getAmount(), "Card", "Paid");
    }

    private void deleteMemberLocal(String memberId) {
        members.remove(memberId);
        memberTrainerAssignments.remove(memberId);
        memberPasswordHashes.remove(memberId);
        progressEntries.remove(memberId);
        savedMeals.remove(memberId);
        attendanceEntries.removeIf(entry -> memberId.equals(entry.getMemberId()));
        paymentRecords.removeIf(record -> memberId.equals(record.getMemberId()));
    }

    private void addPaymentForMemberLocal(MemberRecord memberRecord, LocalDate paymentDate, double amount, String method, String status) {
        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ENGLISH);
        paymentRecords.add(new PaymentRecord(
                paymentId,
                memberRecord.getMember().getMemberId(),
                memberRecord.getMember().getFullName(),
                memberRecord.getMembership().getMembershipType(),
                memberRecord.getMembership().getTrainingType(),
                amount,
                paymentDate,
                method,
                status
        ));
    }

    private void updateAttendanceProgressLocal(String memberId) {
        ProgressEntry current = progressEntries.getOrDefault(memberId, new ProgressEntry(0, 0, 0, 0));
        List<AttendanceEntry> entries = getAttendanceForMember(memberId);
        int present = (int) entries.stream().filter(entry -> "Present".equalsIgnoreCase(entry.getStatus())).count();
        int total = entries.size();
        int rate = total == 0 ? current.getGoalProgressPercent() : (int) Math.round((present * 100.0) / total);
        progressEntries.put(memberId, new ProgressEntry(current.getWeightKg(), current.getBmi(), present, rate));
    }

    private String generateLocalMemberId() {
        int next = 1000 + members.size() + 1;
        while (members.containsKey(String.valueOf(next))) {
            next++;
        }
        return String.valueOf(next);
    }

    private void seedData() {
        MemberRecord demoOne = createSeedMember("1001", "Rahul Sharma", 25, "Male", "9876543210", "rahul@example.com",
                "Mumbai", "member123", "Muscle Gain", "Monthly", "Personal Trainer", LocalDate.now().minusDays(12), "Aarav Singh", 74.5, 23.1, 67);
        MemberRecord demoTwo = createSeedMember("1002", "Aisha Khan", 28, "Female", "9123456780", "aisha@example.com",
                "Pune", "member123", "Fat Loss", "Yearly", "Common Gym", LocalDate.now().minusMonths(2), "Neha Patel", 64.2, 22.4, 82);
        MemberRecord demoThree = createSeedMember("1003", "Vikram Nair", 31, "Male", "9988776655", "vikram@example.com",
                "Bengaluru", "member123", "Strength", "Monthly", "Personal Trainer", LocalDate.now().minusDays(25), "Rohan Mehta", 81.7, 25.0, 43);
        members.put(demoOne.getMember().getMemberId(), demoOne);
        members.put(demoTwo.getMember().getMemberId(), demoTwo);
        members.put(demoThree.getMember().getMemberId(), demoThree);
        memberPasswordHashes.put("1001", md5("member123"));
        memberPasswordHashes.put("1002", md5("member123"));
        memberPasswordHashes.put("1003", md5("member123"));

        admins.put("ADMIN", new Admin("ADMIN", md5("admin123"), "999999", "SUPER_ADMIN"));

        seedFoodAndWorkoutData();
        seedAttendanceData();
        seedRecipeData();

        addPaymentForMemberLocal(demoOne, LocalDate.now().minusMonths(5), 3500, "Card", "Paid");
        addPaymentForMemberLocal(demoOne, LocalDate.now().minusMonths(3), 3500, "UPI", "Paid");
        addPaymentForMemberLocal(demoTwo, LocalDate.now().minusMonths(4), 18000, "Net Banking", "Paid");
        addPaymentForMemberLocal(demoThree, LocalDate.now().minusMonths(2), 3500, "Card", "Paid");
        addPaymentForMemberLocal(demoOne, LocalDate.now().minusMonths(1), 3500, "Cash", "Paid");
        addPaymentForMemberLocal(demoThree, LocalDate.now(), 3500, "UPI", "Paid");
    }

    private MemberRecord createSeedMember(String memberId, String fullName, int age, String gender, String phone, String email,
                                          String address, String password, String fitnessGoal, String membershipType,
                                          String trainingType, LocalDate startDate, String trainerName,
                                          double weightKg, double bmi, int goalProgressPercent) {
        Membership membership = new Membership(membershipType, trainingType, calculateAmount(membershipType, trainingType),
                startDate, calculateExpiryDate(startDate, membershipType), "Active");
        Member member = new Member(memberId, fullName, age, gender, phone, email, address, password, fitnessGoal);
        memberTrainerAssignments.put(memberId, trainerName);
        progressEntries.put(memberId, new ProgressEntry(weightKg, bmi, 0, goalProgressPercent));
        return new MemberRecord(member, membership);
    }

    private void seedFoodAndWorkoutData() {
        trainers.add(new TrainerProfile("Aarav Singh", "Strength & Conditioning", "Mon-Sat 6AM-2PM", 8, "Builds heavy compound-based programs for strength and confidence."));
        trainers.add(new TrainerProfile("Neha Patel", "Fat Loss & Functional Training", "Mon-Fri 2PM-9PM", 6, "Improves mobility, conditioning, and sustainable body composition change."));
        trainers.add(new TrainerProfile("Rohan Mehta", "Bodybuilding", "Mon-Sat 7AM-5PM", 10, "Designs split routines and hypertrophy blocks for muscle gain."));

        dietMeals.add(new DietMeal("Muscle Gain", "Breakfast", "Oats Banana Protein Bowl", 520, 32, 58, 14, "High-carb pre-workout breakfast."));
        dietMeals.add(new DietMeal("Muscle Gain", "Lunch", "Chicken Rice Power Plate", 680, 46, 62, 18, "Lean protein with recovery carbs."));
        dietMeals.add(new DietMeal("Fat Loss", "Breakfast", "Egg White Oats Scramble", 320, 28, 26, 8, "High protein and filling."));
        dietMeals.add(new DietMeal("Fat Loss", "Dinner", "Paneer Veg Lite Plate", 360, 24, 12, 20, "Light but protein-forward."));
        dietMeals.add(new DietMeal("Maintenance", "Lunch", "Rice Paneer Combo", 510, 26, 48, 18, "Moderate calories and protein."));
        dietMeals.add(new DietMeal("Strength", "Breakfast", "Egg Rice Strength Bowl", 540, 31, 49, 19, "Balanced fuel for heavy compound sessions."));
        dietMeals.add(new DietMeal("Strength", "Dinner", "Chicken Paneer Recovery Plate", 610, 48, 18, 28, "Higher protein recovery meal after intense training."));

        workoutPlans.add(new WorkoutPlan("Monday", "Chest", "Bench Press, Incline DB Press, Cable Fly, Push-Ups", "4x8-12", "60-90 sec"));
        workoutPlans.add(new WorkoutPlan("Tuesday", "Back", "Lat Pulldown, Seated Row, Deadlift, Face Pull", "4x8-12", "75-90 sec"));
        workoutPlans.add(new WorkoutPlan("Wednesday", "Legs", "Squat, Leg Press, Romanian Deadlift, Calf Raise", "4x8-12", "90 sec"));
        workoutPlans.add(new WorkoutPlan("Thursday", "Shoulders", "Overhead Press, Lateral Raise, Rear Delt Fly, Shrugs", "4x10-15", "60 sec"));
        workoutPlans.add(new WorkoutPlan("Friday", "Arms", "Barbell Curl, Hammer Curl, Tricep Pushdown, Dips", "4x10-12", "45-60 sec"));
        workoutPlans.add(new WorkoutPlan("Saturday", "Cardio + Core", "HIIT Intervals, Plank, Hanging Knee Raise, Russian Twist", "5 rounds", "30-45 sec"));

        addDefaultEquipment();

        kitchenItems.add(new KitchenItem("Chicken Breast", "Protein", 165, 31, 0, 4));
        kitchenItems.add(new KitchenItem("Eggs", "Protein", 155, 13, 1, 11));
        kitchenItems.add(new KitchenItem("Oats", "Carb", 389, 17, 66, 7));
        kitchenItems.add(new KitchenItem("Rice", "Carb", 130, 2, 28, 0));
        kitchenItems.add(new KitchenItem("Paneer", "Protein", 265, 18, 3, 20));
        kitchenItems.add(new KitchenItem("Banana", "Fruit", 89, 1, 23, 0));
        kitchenItems.add(new KitchenItem("Spinach", "Vegetable", 23, 3, 4, 0));
        kitchenItems.add(new KitchenItem("Peanut Butter", "Fat", 588, 25, 20, 50));
    }

    private void seedAttendanceData() {
        YearMonth month = YearMonth.now();
        for (MemberListRow row : getMemberRows()) {
            for (int day = 1; day <= Math.min(20, month.lengthOfMonth()); day++) {
                LocalDate date = month.atDay(day);
                if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    continue;
                }
                if ("1003".equals(row.getMemberId()) && day % 4 == 0) {
                    attendanceEntries.add(new AttendanceEntry(row.getMemberId(), date, "Absent", null, null));
                } else if ("1002".equals(row.getMemberId()) && day % 5 == 0) {
                    attendanceEntries.add(new AttendanceEntry(row.getMemberId(), date, "Late", LocalTime.of(8, 18), LocalTime.of(9, 34)));
                } else {
                    attendanceEntries.add(new AttendanceEntry(row.getMemberId(), date, "Present", LocalTime.of(7, 45), LocalTime.of(9, 5)));
                }
            }
        }
    }

    private void seedRecipeData() {
        savedMeals.put("1001", new ArrayList<>(Arrays.asList(
                new RecipeSuggestion("Power Breakfast Bowl", Arrays.asList("Oats", "Banana", "Peanut Butter"),
                        Arrays.asList("Blend oats.", "Top with fruit.", "Serve after training."), 520, 26, 58, 14),
                new RecipeSuggestion("Lean Recovery Plate", Arrays.asList("Chicken Breast", "Rice", "Spinach"),
                        Arrays.asList("Cook chicken.", "Steam rice.", "Plate with spinach."), 490, 38, 42, 10)
        )));
        savedMeals.put("1002", new ArrayList<>(Collections.singletonList(
                new RecipeSuggestion("Fat Loss Skillet", Arrays.asList("Eggs", "Spinach"),
                        Arrays.asList("Whisk eggs.", "Saute spinach.", "Combine and serve."), 240, 19, 5, 14)
        )));
    }

    private String defaultTrainerName() {
        return trainers.isEmpty() ? "Unassigned" : trainers.get(0).getName();
    }

    private void ensureEquipmentCatalog() {
        Map<String, EquipmentItem> byId = new LinkedHashMap<>();
        for (EquipmentItem item : equipmentItems) {
            byId.put(item.getEquipmentId(), item);
        }
        for (EquipmentItem item : defaultEquipmentCatalog()) {
            byId.putIfAbsent(item.getEquipmentId(), item);
        }
        equipmentItems.clear();
        equipmentItems.addAll(byId.values());
    }

    private void addDefaultEquipment() {
        equipmentItems.addAll(defaultEquipmentCatalog());
    }

    private List<EquipmentItem> defaultEquipmentCatalog() {
        return Arrays.asList(
                new EquipmentItem("EQ-001", "Treadmill", "Cardio", 6, "Excellent"),
                new EquipmentItem("EQ-002", "Bench Press", "Strength", 3, "Excellent"),
                new EquipmentItem("EQ-003", "Dumbbell Rack", "Free Weights", 2, "Good"),
                new EquipmentItem("EQ-004", "Lat Pulldown Machine", "Strength", 2, "Good"),
                new EquipmentItem("EQ-005", "Stationary Bike", "Cardio", 4, "Excellent"),
                new EquipmentItem("EQ-006", "Leg Press Machine", "Strength", 2, "Excellent"),
                new EquipmentItem("EQ-007", "Smith Machine", "Strength", 2, "Good"),
                new EquipmentItem("EQ-008", "Elliptical Trainer", "Cardio", 3, "Excellent"),
                new EquipmentItem("EQ-009", "Cable Crossover", "Strength", 2, "Good"),
                new EquipmentItem("EQ-010", "Seated Row Machine", "Strength", 2, "Good"),
                new EquipmentItem("EQ-011", "Chest Press Machine", "Strength", 2, "Excellent"),
                new EquipmentItem("EQ-012", "Shoulder Press Machine", "Strength", 2, "Good"),
                new EquipmentItem("EQ-013", "Leg Extension Machine", "Strength", 2, "Good"),
                new EquipmentItem("EQ-014", "Leg Curl Machine", "Strength", 2, "Good"),
                new EquipmentItem("EQ-015", "Adjustable Benches", "Strength", 8, "Excellent"),
                new EquipmentItem("EQ-016", "Barbell Set", "Free Weights", 5, "Excellent"),
                new EquipmentItem("EQ-017", "Kettlebell Set", "Functional", 2, "Good"),
                new EquipmentItem("EQ-018", "Battle Ropes", "Functional", 2, "Good"),
                new EquipmentItem("EQ-019", "Rowing Machine", "Cardio", 2, "Excellent"),
                new EquipmentItem("EQ-020", "Assault Bike", "Cardio", 2, "Excellent"),
                new EquipmentItem("EQ-021", "Pull-Up Assist Machine", "Strength", 1, "Good"),
                new EquipmentItem("EQ-022", "Hack Squat Machine", "Strength", 1, "Good"),
                new EquipmentItem("EQ-023", "Ab Crunch Machine", "Core", 2, "Good"),
                new EquipmentItem("EQ-024", "Foam Roller Station", "Recovery", 6, "Excellent")
        );
    }

    private String normalizeMemberId(String memberId) {
        String value = memberId == null ? "" : memberId.trim();
        if (value.toUpperCase(Locale.ENGLISH).startsWith("GYM-")) {
            return value.substring(4);
        }
        return value;
    }

    private String normalizeGoal(String goal) {
        String value = goal == null ? "" : goal.trim();
        if (value.equalsIgnoreCase("Weight Loss")) {
            return "Fat Loss";
        }
        if (value.equalsIgnoreCase("Fat Loss")) {
            return "Fat Loss";
        }
        if (value.equalsIgnoreCase("Muscle Gain")) {
            return "Muscle Gain";
        }
        if (value.equalsIgnoreCase("Strength")) {
            return "Strength";
        }
        if (value.equalsIgnoreCase("Maintenance")) {
            return "Maintenance";
        }
        return value;
    }

    private KitchenItem pickByCategory(List<KitchenItem> items, String category) {
        return items.stream()
                .filter(item -> item.getCategory().equalsIgnoreCase(category))
                .findFirst()
                .orElse(null);
    }

    private int recommendedPortion(KitchenItem item, int proteinPortion, int carbPortion, int vegPortion, int fruitPortion, int fatPortion) {
        String category = item.getCategory().toLowerCase(Locale.ENGLISH);
        if (category.contains("protein")) {
            return proteinPortion;
        }
        if (category.contains("carb")) {
            return carbPortion;
        }
        if (category.contains("vegetable")) {
            return vegPortion;
        }
        if (category.contains("fruit")) {
            return fruitPortion;
        }
        if (category.contains("fat")) {
            return fatPortion;
        }
        return 80;
    }

    private int scaledValue(int per100g, int grams) {
        return (int) Math.round(per100g * (grams / 100.0));
    }

    private String buildRecipeName(String planType, String goal, KitchenItem protein, KitchenItem carb, KitchenItem veg, KitchenItem fruit) {
        String goalPrefix = goal.equals("Fat Loss") ? "Lean"
                : goal.equals("Muscle Gain") ? "Power"
                : goal.equals("Strength") ? "Strong"
                : "Balanced";
        if ("Breakfast".equalsIgnoreCase(planType)) {
            if (containsName(protein, "Egg")) {
                return goalPrefix + " Egg Breakfast Plate";
            }
            if (containsName(carb, "Oats")) {
                return goalPrefix + " Oats Fuel Bowl";
            }
        }
        if ("Snacks".equalsIgnoreCase(planType)) {
            return goalPrefix + " Snack Box";
        }
        if (protein != null && carb != null) {
            return goalPrefix + " " + shortName(protein.getName()) + " and " + shortName(carb.getName()) + " " + dishSuffix(planType);
        }
        if (protein != null && veg != null) {
            return goalPrefix + " " + shortName(protein.getName()) + " Veg " + dishSuffix(planType);
        }
        if (fruit != null) {
            return goalPrefix + " Fruit Energy Bowl";
        }
        return goalPrefix + " Custom " + dishSuffix(planType);
    }

    private String dishSuffix(String planType) {
        if ("Dinner".equalsIgnoreCase(planType)) {
            return "Skillet";
        }
        if ("Lunch".equalsIgnoreCase(planType)) {
            return "Plate";
        }
        if ("Snacks".equalsIgnoreCase(planType)) {
            return "Box";
        }
        return "Bowl";
    }

    private List<String> buildRecipeSteps(String planType, String goal, KitchenItem protein, KitchenItem carb,
                                          KitchenItem veg, KitchenItem fruit, KitchenItem fatSource, List<KitchenItem> selectedItems) {
        List<String> steps = new ArrayList<>();
        steps.add("Set out the selected ingredients and keep portions aligned with a " + goal.toLowerCase(Locale.ENGLISH) + " meal.");
        if (protein != null) {
            steps.add("Cook the " + protein.getName().toLowerCase(Locale.ENGLISH) + " first until fully done and lightly browned.");
        }
        if (carb != null) {
            if (containsName(carb, "Oats")) {
                steps.add("Cook the oats with a splash of water until soft and creamy.");
            } else if (containsName(carb, "Rice")) {
                steps.add("Steam or warm the rice until fluffy so it can carry the meal.");
            } else {
                steps.add("Prepare the " + carb.getName().toLowerCase(Locale.ENGLISH) + " as the main energy base.");
            }
        }
        if (veg != null) {
            steps.add("Fold in the " + veg.getName().toLowerCase(Locale.ENGLISH) + " near the end to keep color and texture.");
        }
        if (fruit != null) {
            steps.add("Add the " + fruit.getName().toLowerCase(Locale.ENGLISH) + " last for freshness and natural sweetness.");
        }
        if (fatSource != null) {
            steps.add("Finish with a controlled amount of " + fatSource.getName().toLowerCase(Locale.ENGLISH) + " for flavor and satiety.");
        }
        if ("Snacks".equalsIgnoreCase(planType)) {
            steps.add("Pack the components into a quick snack portion that is easy to carry after training.");
        } else {
            steps.add("Plate the meal with the protein as the anchor, carbs beside it, and extras on top for a clean gym-style finish.");
        }
        if (selectedItems.size() == 1) {
            steps.add("Pair this single-ingredient idea with water or black coffee if you need a lighter pre-workout option.");
        }
        return steps;
    }

    private boolean containsName(KitchenItem item, String token) {
        return item != null && item.getName().toLowerCase(Locale.ENGLISH).contains(token.toLowerCase(Locale.ENGLISH));
    }

    private String shortName(String value) {
        if (value == null || value.isBlank()) {
            return "Chef";
        }
        return value.replace(" Breast", "").replace(" Machine", "").trim();
    }

    private String md5(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] hash = digest.digest((value == null ? "" : value).getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("MD5 algorithm not available", ex);
        }
    }
}
