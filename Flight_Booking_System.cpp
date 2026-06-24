#include <iostream>
#include <string>
#include <fstream>
#include <cctype>
#include <iomanip>
using namespace std;


struct Name {
	string firstName;
	string lastName;
};

struct User {
	Name fullName;
	string mobileNumber;
	string email;
	string username;
	string password;
};

struct Booking {
	Name fullName;
	int departFromTo;
	string departDate;
	int departTime;
	int returnFromTo;
	string returnDate;
	int returnTime;
};

struct CheckInPassenger {
	Name passengerName;
	string passportNumber;
	Name contactName;
	string contactNumber;
};

struct PaymentCheckIn {
	double totalAmount;
	string paymentStatus;
	CheckInPassenger passengers[10];
	string checkInStatus;
};

#define SIZE 100 
string currentUser = "lily";
Booking flight = { {"Lily Lee Li", "Ling"}, 7, "12/08/2025", 1, 8, "14/08/2025", 3 };
int noTickets = 3;

void menu();
void FlightSchedule();
void readUser(User users[], int& userCount);
void registration();
int login(User[], int userCount);
void performBooking();
void readBooking(Booking bookings[], int& totalPassengers);
void editBooking(Booking bookings[], int totalPassengers);
void payment();
void readPaymentCheckIn(PaymentCheckIn& payinfo, const string& currentUser, int noTickets);
void checkIn(PaymentCheckIn& payinfo, const string& currentUser, int noTickets);
void printInvoice(Booking bookings[], PaymentCheckIn payInfo);

//for decoration 
void centerText(const string& text, int width = 100) {
	int padding = (width - text.length()) / 2;
	if (padding > 0) {
		cout << string(padding, ' ') << text << endl;
	}
	else {
		cout << text << endl; // If too long, just print it
	}
}
//for decoration 
int centerPromptInt(const string& prompt, int width = 100) {
	int padding = (width - prompt.length()) / 2;
	cout << string(padding, ' ') << prompt;

	int input;
	cin >> input;
	cin.ignore(numeric_limits<streamsize>::max(), '\n');  // clear input buffer
	return input;
}


int main() {
	system("color 9F");
	int choice, contRL = 0, result;
	User* users = new User[SIZE];
	int userCount = 0;
	bool loginSuccess = false;
	int totalPassengers = 0; // Declare the totalPassengers integer
	int cont = 1;
	int select = 0;
	const int MAX_BOOKINGS = 50; // Define a maximum size for the bookings array
	Booking bookings[MAX_BOOKINGS]; // Declare the bookings array
	PaymentCheckIn payInfo;

	do {
		cout << "\t                   __      __        __\n";
		centerText("  /  \\    /  \\ ____ |  | ____  ____    _____   ____ ");
		centerText("  \\   \\/\\/   // __ \\|  |/ ___\\/  _ \\  /     \\ / __ \\");
		centerText("   \\        /|  ___/|  |  \\__(  <_> )|  Y Y  | ___ /");
		centerText("    \\__/\\__/  \\____\\|__|\\_____>____/ |__|_|__|\\____\\");
		centerText("------------------------------------------------------");
		centerText("      _ ____      _ _  __     _    _      _     _              ");
		centerText("     | / ___|    | | |/ /    / \\  (_)_ __| |   (_)_ __   ___   ");
		centerText("     | \\___ \\ _  | | ' /    / _ \\ | | '__| |   | | '_ \\ / _ \\  ");
		centerText("     | |___) | |_| | . \\   / ___ \\| | |  | |___| | | | |  __/  ");
		centerText("\\____/|____/  \___/|_|\\_\\/_/   \\_\\_|_|  |_____|_|_| |_|\\___|");


		cout << "\n";
		centerText("1. Register New User");
		centerText("2. Login");
		centerText("3. Quit");
		cout << "\n";
		int choice = centerPromptInt("Choice: ");
		cin.ignore();

		if (choice == 1) {
			registration();
			cout << "Do you want to continue login? (1 - yes, 2 - no): ";
			cin >> contRL;

			if (contRL == 2)
				return 0;
		}
		else if (choice == 2) {
			readUser(users, userCount);
			result = login(users, userCount);
			switch (result) {
			case 1:
				cout << "Login Successfully!" << endl;
				loginSuccess = true;
				break;
			case 2:
			case 3:
			case 4:
				cout << "Login failed. Please try again." << endl;
				cout << "Do you want to continue register / login ? (1 - yes, 2 - no) : ";
				cin >> contRL;
				if (contRL == 2) {
					return 0;
				}
				break;
			default:
				cout << "Unexpected error." << endl;
			}
		}
		else return 0;

		if (loginSuccess) break;

		system("cls");
	} while (contRL == 1);


	FlightSchedule();

	do {
		system("cls"); // Clear screen

		// 4. Display username
		centerText("========================================");
		centerText("   FLIGHT BOOKING MENU");
		centerText("========================================");
		centerText("Username: " + currentUser);

		menu(); // Show menu options

		// 5. Read booking
		readBooking(bookings, totalPassengers);

		// 6. Assign number of tickets
		noTickets = totalPassengers;

		// 7. Read payment and check-in info
		readPaymentCheckIn(payInfo, currentUser, noTickets);

		// Input validation
		string userInput;
		cout << "Choice: ";
		getline(cin >> std::ws, userInput); // Read as string first

		bool isValid = true;
		for (int i = 0; i < userInput.length(); i++) {
			if (!isdigit(userInput[i])) {
				isValid = false;
				break;
			}
		}

		if (!isValid) {
			cout << "Invalid input. Please enter a valid number (1-6)." << endl;
			system("pause");
			continue; // Restart loop
		}

		int select = 0;
		try {
			select = stoi(userInput); // Safe conversion to integer
		}
		catch (exception& e) {
			cout << "Invalid input. Please enter a valid number (1-6)." << endl;
			system("pause");
			continue; // Restart loop
		}

		system("cls"); // Clear screen after selection

		// 8. Selection using if...else
		if (select == 1) {
			performBooking(); // Function call to book tickets
		}
		else if (select == 2) {
			if (totalPassengers > 0) {
				editBooking(bookings, totalPassengers); // Edit booking
			}
			else {
				cout << "No booking is available!" << endl;
			}
		}
		else if (select == 3) {
			if (totalPassengers > 0) {
				if (payInfo.paymentStatus == "paid") {
					cout << "Payment already completed." << endl;
				}
				else {
					flight = bookings[0]; // Save flight details if needed
					payment(); // Call payment function
				}
			}
			else {
				cout << "No booking is available!" << endl;
			}
		}
		else if (select == 4) {
			if (totalPassengers > 0) {
				if (payInfo.paymentStatus != "paid") {
					cout << "Payment Status: Not paid" << endl;
					cout << "Payment not made yet. Please complete payment before check-in." << endl;
				}
				else {
					checkIn(payInfo, currentUser, noTickets); // Call check-in function
				}
			}
			else {
				cout << "No booking is available!" << endl;
			}

		}
		else if (select == 5) {
			if (totalPassengers > 0) {
				printInvoice(bookings, payInfo); // Print invoice
			}
			else {
				cout << "No booking is available!" << endl;
			}
		}
		else if (select == 6) {
			break; // Exit the loop
		}
		else {
			cout << "Not available" << endl;
		}

		if (select == 1 || select == 2) {
			ofstream outFile(currentUser + "_paymentCheckIn.txt");
			ofstream outFile1(currentUser + "_invoice.txt");
			outFile << "NULL\n";
			outFile1 << "NULL\n";
		}

		cout << "Do you want to continue? (1-yes, 2-no): ";
		cin >> cont;
		cin.ignore();

	} while (cont == 1);
	return 0;
}

void menu() {
	centerText("1. Book Flight Ticket(s)");
	centerText("2. Edit Booking");
	centerText("3. Perform Transaction");
	centerText("4. Check In Flight");
	centerText("5. Print Invoice");
	centerText("6. Quit");
	centerText("========================================");
}

void FlightSchedule() {
	centerText("========================================");
	centerText("  FLIGHT SCHEDULE");
	centerText("========================================");
	centerText("1.  KL - Penang        --> RM200");
	centerText("2.  Penang - KL        --> RM200");
	centerText("3.  KL - Johor         --> RM200");
	centerText("4.  Johor - KL         --> RM200");
	centerText("5.  KL - Singapore     --> RM250");
	centerText("6.  Singapore - KL     --> RM250");
	centerText("7.  KL - Bangkok       --> RM300");
	centerText("8.  Bangkok - KL       --> RM300");
	centerText("----------------------------------------");
	centerText(" Available Departure/Return Time Slots");
	centerText("----------------------------------------");
	centerText("1.  8:00 A.M.");
	centerText("2.  13:00 P.M.");
	centerText("3.  18:00 P.M.");
	centerText("4.  23:00 P.M.");
	centerText("========================================");
}


//get user information stored inside user.txt
void readUser(User users[], int& userCount) {
	ifstream UserProfile("user.txt");
	if (!UserProfile.is_open()) {
		cout << "User Database Error" << endl;
	}

	userCount = 0;

	while (userCount < SIZE &&
		getline(UserProfile, users[userCount].fullName.firstName) &&
		getline(UserProfile, users[userCount].fullName.lastName) &&
		getline(UserProfile, users[userCount].mobileNumber) &&
		getline(UserProfile, users[userCount].email) &&
		getline(UserProfile, users[userCount].username) &&
		getline(UserProfile, users[userCount].password)) {

		userCount++;
	}

	UserProfile.close();
}

void registration() {
	string FirstName, LastName, MobileNo, Email, Username, Password;
	char status;
	ofstream UserProfile("user.txt", ios::app);
	if (!UserProfile.is_open()) {
		cout << "User Database Error" << endl;
	}
	else {
		cout << "Please key in details for registraton" << endl;
		while (true) {
			cout << "First name: ";
			getline(cin, FirstName); // user input their Firstname
			if (FirstName.empty()) { // if there is no any character
				cout << "Please key in characters" << endl;
				continue; //Loop again
			}
			else {
				break;
			}
		}

		while (true) {
			cout << "Last name: ";
			getline(cin, LastName); // user input their Lastname
			if (LastName.empty()) { // if there is no any character
				cout << "Please key in characters" << endl;
				continue; //Loop again
			}
			else {
				break;
			}
		}

		while (true) {
			bool hasDigit = false;
			cout << "Mobile No: ";
			getline(cin, MobileNo); // user input their Mobile No
			for (char m : MobileNo) {
				if (isdigit(m)) hasDigit = true; // verify if the input contains number
			}
			if (!MobileNo.empty() && hasDigit) { // if the input is not empty and contains number
				break;
			}
			else {
				cout << "Please key in numbers" << endl;
				continue; // Loop again
			}
		}

		while (true) {
			cout << "Email: ";
			getline(cin, Email); // user input their Email
			if (Email.empty()) { // if there is no any character
				cout << "Please key in characters" << endl;
				continue; // Loop again
			}
			if (Email.find('@') != string::npos)
				break;
			else {
				cout << "Invalid email format! Please include '@' symbol." << endl;
				continue;
			}
		}

		while (true) {
			cout << "Username: ";
			getline(cin, Username); // user input their Username
			if (Username.empty()) { // if there is no any character
				cout << "Please key in characters" << endl;
				continue; // Loop again
			}
			else {
				break;
			}
		}

		while (true) {
			bool hasSymbol = false, hasUppercase = false, hasDigit = false, hasSpace = false;
			cout << "Password (At least 8 characters (1 symbol, 1 upppercase letter, 1 number)): ";
			getline(cin, Password); // user input their Password

			if (Password.length() < 8) { // verify if the password is more than 8 character
				cout << "Password must be at least 8 characters long" << endl;
				continue; // if no, loop again
			}

			for (char c : Password) {
				if (isspace(c)) hasSpace = true; // verify if the password contain spaces
				if (ispunct(c)) hasSymbol = true; // verify if the password contain symbol
				if (isupper(c)) hasUppercase = true; // verify if the password contain uppercase
				if (isdigit(c)) hasDigit = true; // verify if the password contain digit
			}

			if (hasSpace) { // if the password contain spaces
				cout << "The password cannot contain spaces" << endl;
				continue; // Loop again
			}
			if (hasSymbol && hasUppercase && hasDigit) { // if the password contain symbol, uppercase and digit
				break; // password accepted
			}
			else { // if do not contain symbol, uppercase or digit
				cout << "Please make sure the password fulfill the requirement" << endl;
				continue; // Loop again
			}
		}

		cout << "Confirm to register? (y - yes, n - no): ";
		cin >> status; // Let user to confirm register
		if ((status == 'y') || (status == 'Y')) { // if user confirmed, output all the detail to user.txt
			UserProfile << FirstName << endl;
			UserProfile << LastName << endl;
			UserProfile << MobileNo << endl;
			UserProfile << Email << endl;
			UserProfile << Username << endl;
			UserProfile << Password << endl;
			cout << "Register Successfully!" << endl;
		}
	}
	UserProfile.close(); // Close the UserProfile
	return; // Return
}


//Authenticate a user by checking the provided username and password
int login(User users[], int userCount) {
	string inputUserName, inputPassword;
	bool usernameFound = false;
	bool passwordMatch = false;

	cout << "Username: ";
	cin >> inputUserName;
	cout << "Password: ";
	cin >> inputPassword;

	for (int i = 0; i < userCount; i++) {
		if (inputUserName == users[i].username) {
			usernameFound = true;
			if (inputPassword == users[i].password) {
				passwordMatch = true;
				currentUser = users[i].username;
				break;
			}
		}
	}

	if (usernameFound && passwordMatch) {
		return 1; // Case 1: username and password correct
	}
	else if (usernameFound && !passwordMatch) {
		cout << "Password is incorrect." << endl;
		return 2; // Case 2: username correct, password incorrect
	}
	else if (!usernameFound) {
		// Optional: check if password exists without username
		bool passwordExists = false;
		for (int i = 0; i < userCount; i++) {
			if (inputPassword == users[i].password) {
				passwordExists = true;
				break;
			}
		}
		if (passwordExists) {
			cout << "Username is incorrect." << endl;
			return 3; // Case 3: password correct, username incorrect
		}
		else {
			cout << "Username and password are incorrect." << endl;
			return 4; // Case 4: both incorrect
		}
	}
}

//Function to book a flight ticket
void performBooking() {
	ofstream outfile;
	outfile.open(currentUser + "_Booking.txt");
	if (!outfile) {
		cout << "Failed to create booking file!" << endl;
		return;
	}

	FlightSchedule(); //Display the flight schedule for user to refer
	int numPassengers;
	cout << "Number of passenger(s):";
	cin >> numPassengers;
	cout << "Please provide the details as below:" << endl;
	cout << endl;

	Name name;
	Booking newBooking;

	for (int i = 1; i <= numPassengers; i++) {

		cout << "Passenger " << i << endl;
		cin.ignore();

		//User input details
		cout << "First Name:";
		getline(cin, name.firstName);
		cout << "Last Name:";
		getline(cin, name.lastName);
		cout << "Departure Flight: ";
		cin >> newBooking.departFromTo;
		cout << "Date of Departure (DD/MM/YYYY): ";
		cin >> newBooking.departDate;
		cout << "Slot of Departure: ";
		cin >> newBooking.departTime;
		cout << "Return Flight: ";
		cin >> newBooking.returnFromTo;
		cout << "Date of Return (DD/MM/YYYY): ";
		cin >> newBooking.returnDate;
		cout << "Slot of Return: ";
		cin >> newBooking.returnTime;

		//Save the booking details into the file
		outfile << name.firstName << endl;
		outfile << name.lastName << endl;
		outfile << newBooking.departFromTo << endl;
		outfile << newBooking.departDate << endl;
		outfile << newBooking.departTime << endl;
		outfile << newBooking.returnFromTo << endl;
		outfile << newBooking.returnDate << endl;
		outfile << newBooking.returnTime << endl;

		cout << endl;
	}
	outfile.close();
	noTickets = numPassengers;
}

//read all booking of the file
void readBooking(Booking bookings[], int& totalPassengers) {
	totalPassengers = 0;
	ifstream infile(currentUser + "_Booking.txt");

	if (!infile) {
		cout << "Booking file not found for user: " << currentUser << endl;
		return;
	}

	while (getline(infile, bookings[totalPassengers].fullName.firstName)) {
		getline(infile, bookings[totalPassengers].fullName.lastName);
		infile >> bookings[totalPassengers].departFromTo;
		infile.ignore();
		getline(infile, bookings[totalPassengers].departDate);
		infile >> bookings[totalPassengers].departTime;
		infile >> bookings[totalPassengers].returnFromTo;
		infile.ignore();
		getline(infile, bookings[totalPassengers].returnDate);
		infile >> bookings[totalPassengers].returnTime;
		infile.ignore();

		totalPassengers++;
	}

	infile.close();
	noTickets = totalPassengers;
}

//Function to edit the booking details
void editBooking(Booking bookings[], int totalPassengers) {
	string firstName, lastName, departDate, returnDate;
	int departFromTo, departTime, returnFromTo, returnTime;
	string oldFirstName, oldLastName, newFirstName, newLastName, changeName;
	string newDepartDate, newReturnDate;
	int newDepartFromTo, newDepartTime, newReturnFromTo, newReturnTime;
	int option;
	bool found = false;
	bool groupDetails = false;

	//show flightschedule to let user edit
	FlightSchedule();
	cin.ignore();

	cout << "Enter first name of passenger to edit: ";
	getline(cin, oldFirstName);
	cout << "Enter the last name of passenger to edit: ";
	getline(cin, oldLastName);

	for (int i = 0; i < totalPassengers; i++) {
		if (bookings[i].fullName.firstName == oldFirstName && bookings[i].fullName.lastName == oldLastName) {
			found = true;

			newFirstName = bookings[i].fullName.firstName;
			newLastName = bookings[i].fullName.lastName;
			newDepartFromTo = bookings[i].departFromTo;
			newDepartDate = bookings[i].departDate;
			newDepartTime = bookings[i].departTime;
			newReturnFromTo = bookings[i].returnFromTo;
			newReturnDate = bookings[i].returnDate;
			newReturnTime = bookings[i].returnTime;

			cout << "Change passenger name? (y-yes, n-no): ";
			getline(cin, changeName);
			cin.ignore();

			if (changeName == "y") {
				cout << "Enter new first name: ";
				getline(cin, newFirstName);
				cout << "Enter new last name: ";
				getline(cin, newLastName);
			}

			cout << "Please select the item to amend" << endl;
			cout << "1. Departure Flight" << endl;
			cout << "2. Departure Date" << endl;
			cout << "3. Departure Slot" << endl;
			cout << "4. Return Flight" << endl;
			cout << "5. Return Date" << endl;
			cout << "6. Return Slot" << endl;
			cout << "Select: ";
			cin >> option;
			cin.ignore();

			if (option == 1) {
				cout << "Old departure flight: " << bookings[i].departFromTo << endl;
				cout << "New departure flight: ";
				cin >> newDepartFromTo;
				groupDetails = true;
				cin.ignore();
			}
			else if (option == 2) {
				cout << "Old departure date: " << bookings[i].departDate << endl;
				cout << "New departure date: ";
				getline(cin, newDepartDate);
				groupDetails = true;
			}
			else if (option == 3) {
				cout << "Old departure slot: " << bookings[i].departTime << endl;
				cout << "New departure slot: ";
				cin >> newDepartTime;
				groupDetails = true;
			}
			else if (option == 4) {
				cout << "Old return flight: " << bookings[i].returnFromTo << endl;
				cout << "New return flight: ";
				cin >> newReturnFromTo;
				groupDetails = true;
				cin.ignore();
			}
			else if (option == 5) {
				cout << "Old return date: " << bookings[i].returnDate << endl;
				cout << "New return date: ";
				getline(cin, newReturnDate);
				groupDetails = true;
			}
			else if (option == 6) {
				cout << "Old return slot: " << bookings[i].returnTime << endl;
				cout << "New return slot: ";
				cin >> newReturnTime;
				groupDetails = true;
			}
			//check if user confirm amendment or not
			cout << "Confirm Amendment? (y-yes, n-no): ";
			string confirm;
			cin >> confirm;

			if (confirm == "y") {
				//update name
				bookings[i].fullName.firstName = newFirstName;
				bookings[i].fullName.lastName = newLastName;

				//update flight info for all passengers
				if (groupDetails) {
					for (int j = 0; j < totalPassengers; j++) {
						bookings[j].departFromTo = newDepartFromTo;
						bookings[j].departDate = newDepartDate;
						bookings[j].departTime = newDepartTime;
						bookings[j].returnFromTo = newReturnFromTo;
						bookings[j].returnDate = newReturnDate;
						bookings[j].returnTime = newReturnTime;
					}
				}
			}

			break; //only change one person
		}
	}

	if (!found) {
		cout << "Passenger not found!" << endl;
		return;
	}

	ofstream outfile(currentUser + "_Booking.txt");
	if (!outfile) {
		cout << "Error opening file to save changes!" << endl;
		return;
	}

	for (int i = 0; i < totalPassengers; i++) {
		outfile << bookings[i].fullName.firstName << endl;
		outfile << bookings[i].fullName.lastName << endl;
		outfile << bookings[i].departFromTo << endl;
		outfile << bookings[i].departDate << endl;
		outfile << bookings[i].departTime << endl;
		outfile << bookings[i].returnFromTo << endl;
		outfile << bookings[i].returnDate << endl;
		outfile << bookings[i].returnTime << endl;
	}

	outfile.close();
	cout << "Booking updated successfully!" << endl;
}
void payment() {
	string paymentMethod;
	PaymentCheckIn paymentData;

	// Destination and time slot arrays for lookup
	string destination[] = { "", "KL - Penang", "Penang - KL", "KL - Johor", "Johor - KL", "KL - Singapore", "Singapore - KL", "KL - Bangkok", "Bangkok - KL" };
	string timeSlots[] = { "", "8:00 A.M.", "13:00 P.M.", "18:00 P.M.", "23:00 P.M." };

	// Flight ticket prices based on destination index
	int price[9] = { 0, 200, 200, 200, 200, 250, 250, 300, 300 };
	// Calculate total payment
	double totalAmount = (price[flight.departFromTo] + price[flight.returnFromTo]) * noTickets;

	if (noTickets == 0) { // no booking yet
		cout << "No booking available. Please book your flight ticket(s) first!" << endl;
		return;
	}

	// Display booking and price details
	cout << "Total Flight Ticket(s): " << noTickets << endl;
	cout << "Departure Flight: " << flight.departDate << ", " << destination[flight.departFromTo] << ", " << timeSlots[flight.departTime] << endl;
	cout << "Return Flight: " << flight.returnDate << ", " << destination[flight.returnFromTo] << ", " << timeSlots[flight.returnTime] << endl;
	cout << "Total Payment: (RM " << price[flight.departFromTo] << " + RM " << price[flight.returnFromTo] << ") * " << noTickets << " = RM " << totalAmount << endl;

	// Ask user if they want to continue
	char confirm;
	cout << "Continue for payment? (y-yes, n-no): ";
	cin >> confirm;
	cin.ignore();

	if (tolower(confirm) == 'y') {
		int paymentChoice;
		cout << "Please choose your payment method:\n";
		cout << "1. Credit Card/Debit Card\n";
		cout << "2. Bank Transfer\n";
		cout << "Choice: ";
		cin >> paymentChoice;
		cin.ignore();

		if (paymentChoice == 1) { // Collect card details
			string cardHolderName, cardNumber, cardValidDate, securityCode;

			cout << "Transfer Amount: RM " << totalAmount << endl;
			cout << "Card Holder Name: ";
			getline(cin, cardHolderName);

			cout << "Card Number: ";
			getline(cin, cardNumber);

			cout << "Card Valid Date (MM/YYYY): ";
			getline(cin, cardValidDate);

			cout << "Security Code: ";
			getline(cin, securityCode);
		}
		else if (paymentChoice == 2) {  // Show bank transfer instructions (placeholder)
			cout << "Transfer Amount: RM " << totalAmount << endl;
			cout << "(Bank Transfer instructions would normally be shown here.)" << endl;
		}
		else {
			cout << "Invalid payment method selected. Payment canceled.\n";
			return;
		}

		// Confirm transaction
		char confirmTransaction;
		cout << "Confirm Transaction? (y-yes, n-no): ";
		cin >> confirmTransaction;
		cin.ignore();

		if (tolower(confirmTransaction) == 'y') {  // Save payment and default check-in data
			ofstream outFile(currentUser + "_paymentCheckIn.txt");
			outFile << totalAmount << endl;
			outFile << "paid" << endl;
			outFile << "not check" << endl;

			for (int i = 0; i < noTickets; i++) {
				outFile << "NULL" << endl << "NULL" << endl << "NULL" << endl;
				outFile << "NULL" << endl << "NULL" << endl << "NULL" << endl;
			}

			outFile.close();
			cout << "Payment completed successfully!" << endl;
		}
		else {
			cout << "Transaction canceled.\n";
		}
	}
	else {
		cout << "Payment cancelled." << endl;
	}

	system("pause");
}


void readPaymentCheckIn(PaymentCheckIn& payInfo, const string& currentUser, int noTickets) {
	// Open user's payment/check-in file
	ifstream inFile(currentUser + "_paymentCheckIn.txt");
	if (inFile.fail()) {
		// File not found, initialize with default values
		cout << "No payment/check-in file found for user " << currentUser << "." << endl;
		payInfo.totalAmount = 0.0;
		payInfo.paymentStatus = "Not Paid";
		payInfo.checkInStatus = "Not Checked In";
		for (int i = 0; i < 10; ++i) {
			payInfo.passengers[i].passengerName.firstName = "";
			payInfo.passengers[i].passengerName.lastName = "";
			payInfo.passengers[i].passportNumber = "";
			payInfo.passengers[i].contactName.firstName = "";
			payInfo.passengers[i].contactName.lastName = "";
			payInfo.passengers[i].contactNumber = "";
		}
		return;
	}

	// Read payment and check-in data from file
	inFile >> payInfo.totalAmount;
	inFile.ignore();
	getline(inFile, payInfo.paymentStatus);


	for (int i = 0; i < noTickets; i++) {
		CheckInPassenger& checkIn = payInfo.passengers[i];
		getline(inFile, checkIn.passengerName.firstName);
		getline(inFile, checkIn.passengerName.lastName);
		getline(inFile, checkIn.passportNumber);
		getline(inFile, checkIn.contactName.firstName);
		getline(inFile, checkIn.contactName.lastName);
		getline(inFile, checkIn.contactNumber);
	}

	// Read check-in status last
	getline(inFile, payInfo.checkInStatus);
	inFile.close();
}

void checkIn(PaymentCheckIn& payInfo, const string& currentUser, int noTickets) {
	// Check if user has paid
	if (payInfo.paymentStatus != "paid") {
		cout << "Payment Status: Not paid \n";
		cout << "Payment not made. Please pay before check-in.\n";
		return;
	}
	// Check if already checked in
	if (payInfo.checkInStatus == "Checked") {
		cout << "Already checked in.\n";
		return;
	}

	cout << "\nPayment Status: Paid\n";
	cout << "~Proceed to check in~\n";

	// Loop through all passengers to collect check-in data
	for (int i = 0; i < noTickets; i++) {
		CheckInPassenger& passenger = payInfo.passengers[i];
		cout << "\nPassenger " << i + 1 << endl;

		cout << "First Name: ";
		getline(cin, passenger.passengerName.firstName);

		cout << "Last Name: ";
		getline(cin, passenger.passengerName.lastName);

		cout << "Passport Number: ";
		getline(cin, passenger.passportNumber);

		if (i > 0) {   // Ask if using same contact as previous
			char sameContact;
			cout << "Same contact person as previous? (y-yes, n-no): ";
			cin >> sameContact;
			cin.ignore();

			if (tolower(sameContact) == 'y') {
				int previousIndex;
				cout << "Which same contact person? ";
				cin >> previousIndex;
				cin.ignore();

				passenger.contactName.firstName = payInfo.passengers[previousIndex - 1].contactName.firstName;
				passenger.contactName.lastName = payInfo.passengers[previousIndex - 1].contactName.lastName;
				passenger.contactNumber = payInfo.passengers[previousIndex - 1].contactNumber;
			}
			else {  // Enter new contact info
				cout << "Contact Person First Name: ";
				getline(cin, passenger.contactName.firstName);

				cout << "Contact Person Last Name: ";
				getline(cin, passenger.contactName.lastName);

				cout << "Contact Person Phone Number: ";
				getline(cin, passenger.contactNumber);
			}
		}
		else {
			// For the first passenger, always input new contact person
			cout << "Contact Person First Name: ";
			getline(cin, passenger.contactName.firstName);

			cout << "Contact Person Last Name: ";
			getline(cin, passenger.contactName.lastName);

			cout << "Contact Person Phone Number: ";
			getline(cin, passenger.contactNumber);
		}
	}
	// Final confirmation before saving
	char confirmCheckIn;
	cout << "Confirm Check in? (y-yes, n-no): ";
	cin >> confirmCheckIn;
	cin.ignore();

	if (tolower(confirmCheckIn) == 'y') {
		payInfo.checkInStatus = "Checked";

		// Save check-in details to file
		ofstream outFile(currentUser + "_paymentCheckIn.txt");
		if (!outFile) {
			cout << "Could not save check-in data. Unable to open file for writing.\n";
			return;
		}

		outFile << fixed << setprecision(0) << payInfo.totalAmount << endl; // Save total amount
		outFile << "Paid" << endl;  // Status of payment (Paid)
		for (int i = 0; i < noTickets; i++) {
			CheckInPassenger& passenger = payInfo.passengers[i];
			outFile << passenger.passengerName.firstName << endl;
			outFile << passenger.passengerName.lastName << endl;
			outFile << passenger.passportNumber << endl;
			outFile << passenger.contactName.firstName << endl;
			outFile << passenger.contactName.lastName << endl;
			outFile << passenger.contactNumber << endl;
		}
		outFile << "Checked" << endl; // Status of check-in (at the very end!)

		outFile.close();
		cout << "\nCheck-in completed and saved successfully.\n";
	}
	else {
		cout << "Check-in cancelled.\n";
	}

	cout << "Press Enter to continue...";
	cin.get(); // wait for user to press enter
}

void printInvoice(Booking bookings[], PaymentCheckIn payInfo) {
	string destination[] = { "", "KL - Penang", "Penang - KL", "KL - Johor", "Johor - KL", "KL - Singapore", "Singapore - KL", "KL - Bangkok", "Bangkok - KL" };
	string timeSlots[] = { "", "8:00 A.M.", "13:00 P.M.", "18:00 P.M.", "23:00 P.M." };

	ofstream outFile(currentUser + "_invoice.txt");
	outFile << "+------------------------------------------------+\n";
	outFile << "|        Welcome to JSJK Airline Company         |\n";
	outFile << "+------------------------------------------------+\n";
	outFile << "|   Departure Flight : " << destination[flight.departFromTo] << "\n";
	outFile << "|   Departure Date   : " << flight.departDate << "\n";
	outFile << "|   Departure Slot   : " << timeSlots[flight.departTime] << "\n";
	outFile << "|------------------------------------------------|\n";
	outFile << "|   Return Flight : " << destination[flight.returnFromTo] << "\n";
	outFile << "|   Return Date   : " << flight.returnDate << "\n";
	outFile << "|   Return Slot   : " << timeSlots[flight.returnTime] << "\n";
	outFile << "|------------------------------------------------|\n";
	outFile << "| Total Passengers : " << noTickets << "\n";
	outFile << "|   Total Amount   : RM" << payInfo.totalAmount << "\n";
	outFile << "|   Payment Status : " << payInfo.paymentStatus << "\n";
	outFile << "|   Check-in Status: " << payInfo.checkInStatus << "\n";
	outFile << "|------------------------------------------------|\n";
	for (int i = 0; i < noTickets; i++) {
		outFile << "|   Passenger " << i + 1 << "\n";;
		outFile << "|   Name              : " << bookings[i].fullName.firstName << " " << bookings[i].fullName.lastName << "\n";
		outFile << "|   Passport Number   : " << payInfo.passengers[i].passportNumber << "\n";
		outFile << "|   Contact Person    : " << payInfo.passengers[i].contactName.firstName << " " << payInfo.passengers[i].contactName.lastName << "\n";
		outFile << "|   Contact Mobile No : " << payInfo.passengers[i].contactNumber << "\n";
		outFile << "-------------------------------------------------|\n";
	}
	outFile << "+------------------------------------------------+\n";
	outFile << "|     Thank you for choosing JSJK Airline!       |\n";
	outFile << "+------------------------------------------------+\n";

	outFile.close();

	// Console confirmation
	cout << "\n==================================================\n";
	cout << "  Invoice successfully saved to file: " << currentUser << "_invoice.txt\n";
	cout << "====================================================\n";

	system("pause");
}