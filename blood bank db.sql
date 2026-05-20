CREATE DATABASE bloodbankdb;
USE bloodbankdb;

CREATE TABLE Donor (
  Donor_ID INT AUTO_INCREMENT PRIMARY KEY,
  Name VARCHAR(100),
  Blood_Group VARCHAR(5),
  Age INT,
  Contact VARCHAR(15),
  Address VARCHAR(255)
);

CREATE TABLE Blood_Stock (
  Blood_ID INT AUTO_INCREMENT PRIMARY KEY,
  Blood_Group VARCHAR(5),
  Quantity INT,
  Expiry_Date DATE
);

CREATE TABLE Hospital (
  Hospital_ID INT AUTO_INCREMENT PRIMARY KEY,
  Name VARCHAR(100),
  Location VARCHAR(100),
  Contact VARCHAR(15)
);

CREATE TABLE Request (
  Request_ID INT AUTO_INCREMENT PRIMARY KEY,
  Hospital_ID INT,
  Blood_Group VARCHAR(5),
  Units_Required INT,
  Status VARCHAR(20),
  FOREIGN KEY (Hospital_ID) REFERENCES Hospital(Hospital_ID) ON DELETE CASCADE
);

CREATE TABLE Donation (
  Donation_ID INT AUTO_INCREMENT PRIMARY KEY,
  Donor_ID INT,
  Blood_ID INT,
  Donation_Date DATE,
  FOREIGN KEY (Donor_ID) REFERENCES Donor(Donor_ID) ON DELETE CASCADE,
  FOREIGN KEY (Blood_ID) REFERENCES Blood_Stock(Blood_ID) ON DELETE CASCADE
);

INSERT INTO Donor (Name, Blood_Group, Age, Contact, Address)
VALUES
('Aditi Pawar', 'A+', 21, '9876543210', 'Pune'),
('Rohan Mehta', 'O+', 25, '9988776655', 'Mumbai'),
('Sneha Patil', 'B+', 30, '9001122334', 'Nashik'),
('Arjun Singh', 'AB+', 27, '9123098765', 'Delhi'),
('Meera Joshi', 'O-', 35, '9812345670', 'Pune'),
('Kabir Shah', 'A-', 29, '8899776655', 'Hyderabad'),
('Priya Nair', 'B-', 24, '9012345678', 'Bangalore'),
('Rahul Deshmukh', 'O+', 31, '9090909090', 'Nagpur'),
('Nikita Jain', 'A+', 26, '9500112233', 'Chennai'),
('Varun Kapoor', 'AB-', 28, '9823456789', 'Ahmedabad');

INSERT INTO Blood_Stock (Blood_Group, Quantity, Expiry_Date)
VALUES
('A+', 10, '2025-12-31'),
('O+', 8, '2025-11-30'),
('B+', 6, '2025-12-15'),
('AB+', 4, '2025-12-20'),
('A-', 5, '2025-11-28'),
('B-', 3, '2025-12-10'),
('O-', 2, '2025-11-25'),
('AB-', 4, '2025-12-05');

INSERT INTO Hospital (Name, Location, Contact)
VALUES
('Ruby Hall Clinic', 'Pune', '8765432109'),
('Apollo Hospital', 'Mumbai', '9123456789'),
('Fortis Hospital', 'Delhi', '9112233445'),
('AIIMS', 'Delhi', '9334455667'),
('Sahyadri Hospital', 'Pune', '9008877665');

INSERT INTO Request (Hospital_ID, Blood_Group, Units_Required, Status)
VALUES
(1, 'A+', 2, 'Pending'),
(2, 'O+', 1, 'Approved'),
(3, 'B+', 3, 'Pending'),
(4, 'O-', 1, 'Pending'),
(5, 'AB+', 2, 'Approved');

INSERT INTO Donation (Donor_ID, Blood_ID, Donation_Date)
VALUES
(1, 1, '2025-10-20'),
(2, 2, '2025-10-25'),
(3, 3, '2025-10-15'),
(4, 4, '2025-10-28'),
(5, 7, '2025-10-18'),
(6, 5, '2025-10-22'),
(7, 6, '2025-10-24'),
(8, 2, '2025-10-27'),
(9, 1, '2025-10-19'),
(10, 8, '2025-10-30');

-- When a new donation happens, increase stock
DELIMITER //
CREATE TRIGGER after_donation_insert
AFTER INSERT ON Donation
FOR EACH ROW
BEGIN
  UPDATE Blood_Stock
  SET Quantity = Quantity + 1
  WHERE Blood_ID = NEW.Blood_ID;
END;
//
DELIMITER ;

-- When a hospital request is approved, decrease stock
DELIMITER //
CREATE TRIGGER after_request_update
AFTER UPDATE ON Request
FOR EACH ROW
BEGIN
  IF NEW.Status = 'Approved' THEN
    UPDATE Blood_Stock
    SET Quantity = Quantity - NEW.Units_Required
    WHERE Blood_Group = NEW.Blood_Group;
  END IF;
END;
//
DELIMITER ;

CREATE VIEW Available_Stock AS
SELECT Blood_Group, SUM(Quantity) AS Total_Units
FROM Blood_Stock
WHERE Expiry_Date > CURDATE()
GROUP BY Blood_Group;

DELIMITER $$
CREATE TRIGGER update_stock_after_approval
AFTER UPDATE ON request
FOR EACH ROW
BEGIN
    DECLARE available_units INT;

    -- Only execute if request is approved
    IF NEW.Status = 'Approved' THEN
        SELECT Quantity INTO available_units
        FROM blood_stock
        WHERE Blood_Group = NEW.Blood_Group
        LIMIT 1;

        -- Check if enough units are available
        IF available_units >= NEW.Units_Required THEN
            UPDATE blood_stock
            SET Quantity = Quantity - NEW.Units_Required
            WHERE Blood_Group = NEW.Blood_Group
            LIMIT 1;
        END IF;
    END IF;
END$$
DELIMITER ;

SELECT * FROM blood_stock;

UPDATE request
SET Status = 'Approved'
WHERE Request_ID = 1;
