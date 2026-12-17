# 🎮 Number Guessing Game

A Java Swing-based Number Guessing Game with MySQL database integration.

## Features

- Player name registration
- Three difficulty levels: Easy, Medium, and Hard
- Random number generation
- Attempt counter and game timer
- Win and loss tracking
- Winning animation and sound effects
- MySQL game history
- Top 10 player leaderboard
- GUI built using Java Swing

## Technologies Used

- Java
- Java Swing
- MySQL
- JDBC
- VS Code

## Database

Database name: `number_guessing_game`

Tables:
- `players`
- `game_history`

## How to Run

1. Install Java JDK.
2. Install MySQL.
3. Add MySQL Connector/J to the `lib` folder.
4. Configure your MySQL password in `DatabaseManager.java`.
5. Open the project folder in VS Code.

Compile:

```powershell
javac -cp ".;lib\mysql-connector-j-26.10.0.jar" *.java
```

Run:

```powershell
java -cp ".;lib\mysql-connector-j-26.10.0.jar" NumberGuessingGUI
```

## Developer

Created as a Java programming project to practise GUI development, database connectivity, and object-oriented programming.

## Game Screenshot

![Number Guessing Game](screenshots/game-home.png)
