package gymmanagement.ui;

import gymmanagement.model.Admin;
import gymmanagement.model.MemberRecord;
import gymmanagement.service.GymService;
import gymmanagement.ui.screens.AiChefPanel;
import gymmanagement.ui.screens.AdminDashboardPanel;
import gymmanagement.ui.screens.AttendanceAdminPanel;
import gymmanagement.ui.screens.AuthPanel;
import gymmanagement.ui.screens.DashboardPanel;
import gymmanagement.ui.screens.DietPanel;
import gymmanagement.ui.screens.EquipmentPanel;
import gymmanagement.ui.screens.MembershipPanel;
import gymmanagement.ui.screens.MembersAdminPanel;
import gymmanagement.ui.screens.ProfilePanel;
import gymmanagement.ui.screens.ProgressPanel;
import gymmanagement.ui.screens.ReportsPanel;
import gymmanagement.ui.screens.RevenuePanel;
import gymmanagement.ui.screens.TrainersPanel;
import gymmanagement.ui.screens.WorkoutPanel;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;

public class MainFrame extends JFrame {
    private final GymService service = new GymService();
    private final CardLayout appLayout = new CardLayout();
    private final JPanel appRoot = new JPanel(appLayout);
    private final AuthPanel authPanel;
    private final JPanel mainAppPanel = new JPanel(new BorderLayout());
    private MemberRecord currentMember;
    private String sessionLabel = "MEMBER";
    private boolean adminMode;

    public MainFrame() {
        setTitle("Gym Management System");
        setSize(1360, 860);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainAppPanel.setBackground(AppColors.BG);

        authPanel = new AuthPanel(service, this);

        appRoot.setBorder(BorderFactory.createEmptyBorder());
        appRoot.add(authPanel, "login");
        appRoot.add(mainAppPanel, "app");

        setContentPane(appRoot);
        showLogin();
    }

    public void showLogin() {
        appLayout.show(appRoot, "login");
    }

    public void showRegister() {
        appLayout.show(appRoot, "login");
    }

    public void loginSuccess(MemberRecord memberRecord) {
        currentMember = memberRecord;
        sessionLabel = "MEMBER";
        adminMode = false;
        rebuildMainApp();
        appLayout.show(appRoot, "app");
    }

    public void adminSuccess(Admin admin, MemberRecord previewMember) {
        currentMember = previewMember;
        sessionLabel = "ADMIN | " + admin.getRole();
        adminMode = true;
        rebuildMainApp();
        appLayout.show(appRoot, "app");
    }

    public void logout() {
        currentMember = null;
        sessionLabel = "MEMBER";
        adminMode = false;
        showLogin();
    }

    private void rebuildMainApp() {
        mainAppPanel.removeAll();
        String[] items = adminMode
                ? new String[]{"Dashboard", "Members", "Attendance", "Revenue", "Equipment", "Reports"}
                : new String[]{"Dashboard", "Diet Plan", "Workout Plan", "Equipment", "Membership", "Trainers", "Progress", "AI Chef", "Profile"};
        SidebarPanel sidebar = new SidebarPanel(sessionLabel, items);
        JPanel content = new JPanel(new CardLayout());
        content.setBackground(AppColors.BG);

        if (adminMode) {
            content.add(new AdminDashboardPanel(service), "Dashboard");
            content.add(new MembersAdminPanel(service), "Members");
            content.add(new AttendanceAdminPanel(service), "Attendance");
            content.add(new RevenuePanel(service), "Revenue");
            content.add(new EquipmentPanel(service), "Equipment");
            content.add(new ReportsPanel(service), "Reports");
        } else {
            content.add(new DashboardPanel(currentMember, service), "Dashboard");
            content.add(new DietPanel(currentMember, service), "Diet Plan");
            content.add(new WorkoutPanel(service), "Workout Plan");
            content.add(new EquipmentPanel(service), "Equipment");
            content.add(new MembershipPanel(currentMember), "Membership");
            content.add(new TrainersPanel(currentMember, service), "Trainers");
            content.add(new ProgressPanel(currentMember, service), "Progress");
            content.add(new AiChefPanel(currentMember, service), "AI Chef");
            content.add(new ProfilePanel(currentMember), "Profile");
        }

        sidebar.bind((CardLayout) content.getLayout(), content, this);

        mainAppPanel.add(sidebar, BorderLayout.WEST);
        mainAppPanel.add(content, BorderLayout.CENTER);
        mainAppPanel.revalidate();
        mainAppPanel.repaint();
    }
}
