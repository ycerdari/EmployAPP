-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Nov 04, 2026 at 09:50 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `hrdb`
--

-- --------------------------------------------------------

--
-- Table structure for table `employee`
--

CREATE TABLE `employee` (
  `seq` int(11) NOT NULL,
  `emp_id` varchar(30) NOT NULL,
  `last_name` varchar(50) NOT NULL,
  `first_name` varchar(50) NOT NULL,
  `middle_initial` char(1) DEFAULT NULL,
  `gender` varchar(10) DEFAULT NULL,
  `birth_date` date DEFAULT NULL,
  `address` varchar(150) DEFAULT NULL,
  `contact_no` varchar(20) DEFAULT NULL,
  `email` varchar(80) DEFAULT NULL,
  `department` varchar(50) DEFAULT NULL,
  `POSITION` varchar(50) DEFAULT NULL,
  `date_hired` date DEFAULT NULL,
  `salary` decimal(10,2) DEFAULT NULL,
  `STATUS` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `employee`
--

INSERT INTO `employee` (`seq`, `emp_id`, `last_name`, `first_name`, `middle_initial`, `gender`, `birth_date`, `address`, `contact_no`, `email`, `department`, `POSITION`, `date_hired`, `salary`, `STATUS`) VALUES
(1, 'EMP-0001', 'Dela Cruz', 'Juan', 'S', 'Male', '2000-05-14', 'Pasig City', '09171234567', 'juan@email.com', 'IT', 'Programmer', '2026-01-15', 25000.00, 'Active'),
(2, 'EMP-0002', 'Custodio', 'Cyril Walter', 'M', 'Male', '2007-02-28', 'Cainta, Rizal', '09123456789', 'cyrilwaltermcustodio@iskolarngbayan.pup.edu.ph', 'Computer Sciences', 'Student', '2025-10-01', 100000.00, 'Active'),
(3, 'EMP-0003', 'CUSTODIO', 'CYRIL WALTER', 'M', 'Male', '2007-02-28', 'CAINTA', '0956-411-2209', 'cyrilwalter01@gmail.com', 'CCIS', 'Student', '2026-10-23', 20000.00, 'Active'),
(4, 'EMP-0004', 'C', 'C', 'C', 'Male', '2020-02-28', 'Baguio City', '09123456789', 'emailme@gmail.com', 'PUP Baguio', 'Student', '2020-02-28', 700000.00, 'Active');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `employee`
--
ALTER TABLE `employee`
  ADD PRIMARY KEY (`emp_id`),
  ADD UNIQUE KEY `seq` (`seq`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `employee`
--
ALTER TABLE `employee`
  MODIFY `seq` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
