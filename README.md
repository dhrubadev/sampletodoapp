# Todo App

A comprehensive todo application built with Spring Boot and Vaadin, featuring task categorization, priority management, reminders, and a modern web interface.

## 📋 Features

- **Task Management**: Create, update, delete, and organize tasks
- **Categories & Tags**: Organize tasks with custom categories and tags
- **Priority Levels**: High, Medium, Low priority assignments
- **Due Dates & Reminders**: Set due dates with customizable reminder notifications
- **Quick Entry**: Fast task creation with minimal input
- **Status Tracking**: Track task progress (Pending, In Progress, Completed)
- **Responsive UI**: Modern web interface built with Vaadin

### Core Functionality

#### Quick Task Entry
- Create new tasks with minimal input required
- Single tap/click + text entry
- Tasks created with default settings (PENDING status, MEDIUM priority)
- Confirmation feedback when task is saved
- Input validation for empty/null titles

#### Task Completion
- Single tap/click to mark tasks as complete using checkboxes
- Completed tasks visually differentiated (greyed out and struck through)
- Satisfying visual feedback when completing tasks (emoji and notifications)
- Toggle functionality to reopen completed tasks
- Tasks maintain completion state in database

#### Task Details Management
- Add optional details to tasks through double-click dialog
- Description/notes field with multi-line text area
- Priority level selection (High, Medium, Low)
- Tags/labels with comma-separated input
- Bulk update all details at once or individually
- Tags displayed in grid with proper formatting

#### Due Dates & Reminders
- Due date scheduling: Set specific due dates and times for tasks
- Smart reminders: Configure reminders (in minutes) before due dates
- Automatic calculations: Reminder times are automatically calculated
- Date validation: Prevents setting due dates in the past
- Query capabilities: Find tasks due today, overdue tasks, and upcoming reminders

#### Work/Personal Separation
- **Category Management**: Organize tasks into categories like Work, Personal, Education, Health, etc.
- **Default Categories**: Quick tasks default to "Personal" category for convenience
- **Category Normalization**: Automatic capitalization and formatting of category names
- **Visual Distinction**: Color-coded category badges in the task grid for easy identification
- **Category Filtering**: Filter tasks by specific categories using dropdown selector
- **Custom Categories**: Create new categories on-the-fly or choose from predefined options

## 🛠️ Technology Stack

- **Backend**: Spring Boot 3.2.0, Java 17
- **Frontend**: Vaadin 24.2.5
- **Database**: H2 (in-memory for development)
- **Build Tool**: Maven
- **Testing**: JUnit 5, Mockito, Spring Boot Test

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Running the Application

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd todo-app
   ```

2. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the application**
   - Open your browser and navigate to `http://localhost:8080`
   - H2 Database Console: `http://localhost:8080/h2-console` (development only)

### Building for Production

```bash
mvn clean package -Pproduction
java -jar target/todo-app-1.0.0.jar
```

## 📦 Project Structure

```
src/
├── main/java/com/todoapp/
│   ├── TodoApplication.java          # Main application class
│   ├── model/Task.java              # Task entity model
│   ├── repository/TaskRepository.java # Data access layer
│   ├── service/TaskService.java     # Business logic layer
│   └── view/MainView.java           # Vaadin UI components
├── main/resources/
│   └── application.properties       # Application configuration
└── test/java/com/todoapp/
    ├── service/TaskServiceTest.java # Unit tests
    ├── view/MainViewTest.java       # UI tests
    └── integration/                 # Integration test suite
```

## 🐳 Docker Support

```bash
# Build and run with Docker
docker-compose up --build
```

## 🧪 Testing

The application includes comprehensive tests covering unit, integration, and behavior scenarios.

```bash
# Run all tests
mvn test

# Run specific test categories
mvn test -Dtest=TaskServiceTest
mvn test -Dtest="*IntegrationTest"
```

### Test Coverage

- **Unit Tests**: Service layer logic and business rules
- **Integration Tests**: End-to-end workflows and database persistence
- **BDD-Style Tests**: User behavior scenarios with Given-When-Then structure

## 🔧 Configuration

### Database Configuration

Development uses H2 in-memory database. For production, update `application.properties`:

```properties
# Production database example (PostgreSQL)
spring.datasource.url=jdbc:postgresql://localhost:5432/todoapp
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
```

### Environment Variables

- `DB_USERNAME`: Database username (production)
- `DB_PASSWORD`: Database password (production)

## 📊 Code Quality

This project follows clean code principles and includes:

- **Clean Architecture**: Layered design with clear separation of concerns
- **TDD Approach**: Comprehensive test coverage with 1.4:1 test-to-source ratio
- **Code Quality**: Consistent formatting, naming conventions, and documentation
- **Security**: Input validation, parameterized queries, and secure defaults

### Quality Metrics

- **Test Coverage**: 25+ test scenarios covering core functionality
- **Code Style**: Consistent formatting and naming conventions
- **Architecture**: Single Responsibility Principle applied throughout
- **Documentation**: Clear method signatures and parameter naming

## 🔐 Security Notes

**Development Setup**:
- H2 console is enabled for development convenience
- Default empty password for H2 database
- CSRF protection disabled for Vaadin development mode

**Production Recommendations**:
- Implement Spring Security with authentication
- Disable H2 console (`spring.h2.console.enabled=false`)
- Use secure database with proper credentials
- Enable HTTPS and security headers
- Add input sanitization for XSS protection

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Development Guidelines

- Follow existing code style and conventions
- Write tests for new features
- Update documentation as needed
- Ensure all tests pass before submitting PR

## 📝 API Reference

### Task Model

```java
Task {
    Long id;
    String title;              // Required
    String description;        // Optional, max 1000 chars
    TaskStatus status;         // PENDING, IN_PROGRESS, COMPLETED
    TaskPriority priority;     // HIGH, MEDIUM, LOW
    String category;           // Required
    Set<String> tags;          // Optional tags
    LocalDateTime dueDate;     // Optional due date
    Integer reminderMinutes;   // Reminder offset in minutes
    LocalDateTime reminderTime; // Calculated reminder time
    LocalDateTime createdAt;   // Auto-generated
    LocalDateTime updatedAt;   // Auto-updated
}
```

### Service Methods

- `createTask(Task)`: Create new task
- `updateTask(Task)`: Update existing task
- `deleteTask(Long)`: Delete task by ID
- `findAllTasks()`: Retrieve all tasks
- `findTasksByCategory(String)`: Filter by category
- `toggleTaskCompletion(Long)`: Toggle task completion status

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For support, please open an issue in the GitHub repository or contact the development team.

---

**Built with ❤️ using Spring Boot and Vaadin**
