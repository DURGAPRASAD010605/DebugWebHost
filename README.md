# College Coding Contest Platform

A complete, production-ready Java Full Stack Coding Contest Platform for college-level coding competitions. This platform allows administrators to manage contests, participants to join and solve problems in an online IDE with automatic evaluation, live leaderboard, real-time timer, and comprehensive admin control.

## Features

### For Participants
- **Secure Login**: Participant ID-based authentication with session management
- **Language Selection**: Choose from C, Java, or Python (one-time selection)
- **Online IDE**: Dark-themed code editor with syntax highlighting
- **Code Execution**: Run code against sample test cases instantly
- **Auto-Submission**: Submit code for evaluation against all test cases
- **Live Timer**: Real-time countdown timer for contest duration
- **Live Leaderboard**: Real-time ranking updates via WebSocket
- **Announcements**: Receive real-time announcements from admin
- **Auto-Save**: Code automatically saved to local storage
- **Submission History**: Track all submissions and their verdicts

### For Administrators
- **Secure Login**: JWT-based authentication
- **Contest Management**: Create, start, pause, resume, end contests
- **Time Control**: Extend contest duration on the fly
- **Leaderboard Control**: Freeze/unfreeze leaderboard
- **Announcement Banner**: Display important messages
- **Participant Management**: Add, edit, delete participants
- **Question Management**: Create and manage coding problems
- **Test Case Management**: Add sample and hidden test cases
- **Submission Monitoring**: View all submissions with verdicts
- **Live Dashboard**: Real-time statistics and activity monitoring
- **Contest Logs**: Audit trail of all admin actions
- **Export Data**: Export participants and leaderboard to CSV

## Technology Stack

### Backend
- **Java 21**: Modern Java with latest features
- **Spring Boot 3.2.0**: Application framework
- **Spring Data JPA**: Database ORM with Hibernate
- **Spring Security**: Authentication and authorization
- **Spring WebSocket**: Real-time communication
- **Spring MVC**: REST API framework
- **MySQL**: Relational database
- **JWT**: Token-based authentication for admin
- **Lombok**: Reduce boilerplate code
- **Bean Validation**: Input validation
- **WebFlux**: Non-blocking HTTP client for Judge0 API

### Frontend
- **HTML5**: Semantic markup
- **CSS3**: Modern styling with glassmorphism effects
- **JavaScript (ES6)**: Client-side logic
- **Fetch API**: AJAX requests
- **SockJS & STOMP**: WebSocket client library
- **Responsive Design**: Mobile-friendly layout

### External Services
- **Judge0 API**: Online code execution and judging

## Prerequisites

- Java 21 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher
- Judge0 API Key (get from [Judge0 CE](https://judge0.com/))

## Installation

### 1. Clone the Repository

```bash
git clone <repository-url>
cd javawebapp
```

### 2. Database Setup

Create a MySQL database named `coding_contest_platform`:

```sql
CREATE DATABASE coding_contest_platform;
```

The application will automatically create tables using the `schema.sql` file on startup.

### 3. Configure Application

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/coding_contest_platform?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root

# JWT Configuration
jwt.secret=YourSuperSecretKeyForJWTTokenGenerationMustBeAtLeast256BitsLong
jwt.expiration=86400000

# Judge0 API Configuration
judge0.api.url=https://judge0-ce.p.rapidapi.com
judge0.api.key=your-judge0-api-key
judge0.api.timeout=30000
```

**Important**: Replace the JWT secret with a secure random string and add your Judge0 API key.

### 4. Build the Project

```bash
mvn clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Default Credentials

### Admin
- **Admin ID**: `ADMIN001`
- **Password**: `admin123`

These are created automatically by the `schema.sql` file. **Change these in production!**

## Project Structure

```
javawebapp/
├── src/
│   ├── main/
│   │   ├── java/com/college/codingcontest/
│   │   │   ├── CodingContestPlatformApplication.java
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   └── WebSocketConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── AdminController.java
│   │   │   │   ├── ParticipantController.java
│   │   │   │   ├── ContestController.java
│   │   │   │   ├── QuestionController.java
│   │   │   │   ├── SubmissionController.java
│   │   │   │   ├── LeaderboardController.java
│   │   │   │   ├── AnnouncementController.java
│   │   │   │   └── WebSocketController.java
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   └── util/
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   │   └── style.css
│   │       │   └── js/
│   │       │       ├── landing.js
│   │       │       ├── admin-login.js
│   │       │       ├── language-selection.js
│   │       │       ├── contest-workspace.js
│   │       │       └── admin-dashboard.js
│   │       ├── templates/
│   │       │   ├── index.html
│   │       │   ├── admin-login.html
│   │       │   ├── language-selection.html
│   │       │   ├── contest-workspace.html
│   │       │   └── admin-dashboard.html
│   │       ├── application.properties
│   │       └── schema.sql
├── pom.xml
└── README.md
```

## API Endpoints

### Admin Endpoints
- `POST /api/admin/login` - Admin login
- `GET /api/admin/profile` - Get admin profile
- `POST /api/admin/create` - Create new admin
- `PUT /api/admin/update/{adminId}` - Update admin

### Participant Endpoints
- `POST /api/participant/login` - Participant login
- `POST /api/participant/select-language` - Select programming language
- `GET /api/participant/profile` - Get participant profile
- `GET /api/participant/all` - Get all participants
- `GET /api/participant/online` - Get online participants
- `POST /api/participant/create` - Create participant
- `PUT /api/participant/update/{id}` - Update participant
- `DELETE /api/participant/delete/{id}` - Delete participant
- `POST /api/participant/logout` - Logout

### Contest Endpoints
- `GET /api/contest/active` - Get active contest
- `GET /api/contest/{id}` - Get contest by ID
- `POST /api/contest/create` - Create contest
- `PUT /api/contest/update/{id}` - Update contest
- `POST /api/contest/{id}/start` - Start contest
- `POST /api/contest/{id}/pause` - Pause contest
- `POST /api/contest/{id}/resume` - Resume contest
- `POST /api/contest/{id}/end` - End contest
- `POST /api/contest/{id}/extend` - Extend contest time
- `POST /api/contest/{id}/toggle-leaderboard` - Toggle leaderboard freeze
- `POST /api/contest/{id}/banner` - Update announcement banner
- `GET /api/contest/{id}/logs` - Get contest logs
- `GET /api/contest/{id}/remaining-time` - Get remaining time

### Question Endpoints
- `GET /api/questions/contest/{contestId}` - Get questions by contest
- `GET /api/questions/{id}` - Get question by ID
- `POST /api/questions/create` - Create question
- `PUT /api/questions/update/{id}` - Update question
- `DELETE /api/questions/delete/{id}` - Delete question
- `GET /api/questions/{questionId}/testcases` - Get test cases
- `GET /api/questions/{questionId}/testcases/sample` - Get sample test cases
- `POST /api/questions/testcases/create` - Create test case
- `PUT /api/questions/testcases/update/{id}` - Update test case
- `DELETE /api/questions/testcases/delete/{id}` - Delete test case

### Submission Endpoints
- `POST /api/submission/run` - Run code against sample test cases
- `POST /api/submission/submit` - Submit code for evaluation
- `GET /api/submission/participant/{participantId}` - Get submissions by participant
- `GET /api/submission/question/{questionId}` - Get submissions by question
- `GET /api/submission/{id}` - Get submission by ID
- `GET /api/submission/stats` - Get submission statistics

### Leaderboard Endpoints
- `GET /api/leaderboard` - Get full leaderboard
- `GET /api/leaderboard/top10` - Get top 10
- `GET /api/leaderboard/participant/{participantId}` - Get participant entry
- `POST /api/leaderboard/update` - Update leaderboard

### Announcement Endpoints
- `GET /api/announcements/contest/{contestId}` - Get announcements
- `POST /api/announcements/create` - Create announcement
- `PUT /api/announcements/update/{id}` - Update announcement
- `DELETE /api/announcements/delete/{id}` - Delete announcement

## WebSocket Topics

- `/topic/leaderboard` - Real-time leaderboard updates
- `/topic/timer` - Real-time timer updates
- `/topic/announcements` - Real-time announcements
- `/topic/contest` - Contest status changes

## Security

### Admin Authentication
- JWT (JSON Web Token) based authentication
- Tokens expire after 24 hours (configurable)
- Protected endpoints require `Authorization: Bearer <token>` header

### Participant Authentication
- Session-based authentication
- Session tokens stored in database
- Session timeout: 2 hours (configurable)
- Protected endpoints require `X-Session-Token` header

### Authorization
- Admins can access all endpoints
- Participants can only access participant-specific endpoints
- Participants cannot access admin endpoints
- Participants cannot view hidden test cases

## Deployment

### Production Checklist

1. **Security**
   - Change default admin password
   - Use strong JWT secret (at least 256 bits)
   - Enable HTTPS
   - Configure CORS properly
   - Use environment variables for sensitive data

2. **Database**
   - Use production-grade MySQL instance
   - Enable connection pooling
   - Configure backup strategy
   - Use read replicas if needed

3. **Judge0 API**
   - Use production Judge0 API key
   - Configure rate limits
   - Handle API failures gracefully
   - Consider self-hosted Judge0 instance

4. **Performance**
   - Enable caching
   - Optimize database queries
   - Use CDN for static assets
   - Enable GZIP compression

5. **Monitoring**
   - Enable logging
   - Set up error tracking
   - Monitor API response times
   - Track WebSocket connections

### Docker Deployment (Optional)

Create a `Dockerfile`:

```dockerfile
FROM openjdk:21-jdk-slim
WORKDIR /app
COPY target/coding-contest-platform-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:

```bash
docker build -t coding-contest-platform .
docker run -p 8080:8080 coding-contest-platform
```

## Troubleshooting

### Database Connection Issues
- Verify MySQL is running
- Check database credentials in `application.properties`
- Ensure database exists

### Judge0 API Issues
- Verify API key is correct
- Check API rate limits
- Ensure network connectivity to Judge0

### WebSocket Connection Issues
- Check firewall settings
- Verify WebSocket configuration
- Check browser console for errors

### Build Errors
- Ensure Java 21 is installed
- Verify Maven version
- Clean and rebuild: `mvn clean install`

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License.

## Contact

For questions or support, please contact the development team.

## Acknowledgments

- Judge0 for the code execution API
- Spring Boot team for the excellent framework
- All contributors to this project
