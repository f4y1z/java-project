# Gym Management System Specification

## Goal
Build a Java Swing desktop application for gym members with MySQL-ready persistence through JDBC. The first release should run as a polished demo without external setup, while keeping the code structured so real database integration can replace the seeded data path.

## Main user flow
1. User opens the app on the login screen.
2. Existing member logs in using member ID and password.
3. New member chooses register, fills personal and membership details, and receives a generated member ID.
4. After login, the member lands on a dark-mode dashboard with quick access to plans, trainers, equipment, progress, membership details, and AI Chef.

## Modules
- Authentication
  - Login with member ID and password
  - Register with generated member ID
  - Validation and duplicate checks
- Dashboard
  - Welcome card
  - Membership summary
  - Goal summary
  - CTA cards
- Diet plans
  - Goal-based diet plan recommendations
  - Meal cards for breakfast, lunch, snacks, dinner
- AI Chef
  - Select diet plan category
  - Select available kitchen items from DB/demo data
  - Select fitness goal
  - Generate a recipe using only selected items
  - Save generated meal
- Workout plans
  - Monday to Saturday split
  - Exercises, sets, reps, and rest
- Equipment
  - List gym equipment with quantity and condition
- Membership details
  - Monthly vs yearly
  - Personal trainer vs common gym
  - Amount, status, start and expiry
- Trainers
  - Trainer cards with specialization and availability
- Progress tracking
  - Weight, BMI, attendance, and goal progress
- Profile
  - Member summary and editable-ready placeholder

## Database design
Tables:
- members
- memberships
- trainers
- member_trainers
- diet_plans
- workout_plans
- equipment
- progress
- payments
- kitchen_items
- generated_meals

## Architecture
- `model`: plain domain objects
- `service`: business logic and seeded repository
- `db`: JDBC connection helper
- `ui`: Swing screens, cards, navigation, and theme

## UI direction
- Dark mode base
- Bold red, orange, cyan, and neon green accents
- Rounded cards with heavy contrast
- Sidebar navigation
- Strong typography and workout-style section headers

## Delivery
- Runnable IntelliJ project
- `schema.sql` with seed data
- Swing UI with seeded demo mode
- JDBC helper classes prepared for MySQL integration
