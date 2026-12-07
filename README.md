# 🎲 Board Game Cafe Tracker

**Board Game Cafe Tracker** is a Java-based application designed to manage a board game cafe efficiently. It allows an administrator to manage board games, register members, track game rentals, calculate late fees, and maintain payment records.

The project was developed using **Object-Oriented Programming (OOP)** concepts and provides both Terminal-Based and Java Swing GUI interfaces.

## ✨ Features

- 🔐 Admin Login with Strong Password Protection
- 🔑 Forgot Password and Password Reset
- 🎮 Add, List, and Search Board Games
- 👥 Register Regular and VIP Members
- 📥 Borrow Available Board Games
- 📤 Return Borrowed Games
- 💰 Automatic Late Fee Calculation
- 💳 Payment Methods: Cash, bKash, Nagad, and Card
- 📋 Rental and Payment History
- 💾 Automatic Data Saving Using Text Files
- 🖥️ Terminal-Based and GUI Versions

## 💰 Late Fee System

| Member Type | Late Fee Per Day |
|---|---:|
| Regular Member | Tk 20 |
| VIP Member | Tk 10 |

- Rental period: 7 days
- No late fee for on-time returns.
- Late fees are calculated automatically.

## 🛠️ Technologies Used

- **Language:** Java
- **GUI:** Java Swing
- **IDE:** Visual Studio Code
- **Date Handling:** Java LocalDate
- **Data Storage:** Text File Handling

## 🧠 OOP Concepts Implemented

- Encapsulation
- Inheritance
- Polymorphism
- Abstraction
- Method Overloading
- Method Overriding
- Exception Handling
- File Handling

## 📂 Project Structure

```text
Board-Game-Cafe-Tracker/
│
├── BoardGame.java
├── Member.java
├── RegularMember.java
├── VIPMember.java
├── Rental.java
├── CafeManager.java
├── CafeDataStore.java
├── LoginManager.java
├── GameCafeApp.java
├── GameCafeGUI.java
│
├── board_game_cafe_data.txt
└── admin_login.txt
```

## ▶️ How to Run

**1. Compile the Java files:**

```bash
javac *.java
```

**2. Run the Terminal Version:**

```bash
java GameCafeApp
```

**3. Run the GUI Version:**

```bash
java GameCafeGUI
```

*Note: Keep the correct entry-point files for the selected version. The Terminal and GUI editions use separate `GameCafeApp.java` launcher files.*

## 🧪 Testing

The project was tested with 24 test cases, including:

- Login validation and password reset
- Game and member registration
- Borrowing and returning games
- Late fee calculation
- Payment recording
- Invalid input handling
- Automatic data saving and reloading

**Result: All 24 test cases passed.**

## 🚀 Future Improvements

- Member Login System
- Database Integration (MySQL / SQLite)
- Game Reservation System
- Update and Delete Operations
- Secure Password Hashing
- QR Code-Based Game Borrowing
- Advanced Reports and Analytics

## 👨‍💻 Developed By

**Shudipta Chakraborty**

Course: CSE 124 – Object Oriented Programming Lab

Project: Board Game Cafe Tracker

---

⭐ If you find this project interesting, feel free to explore the source code!
