# Software Engineering Project 

Champernowne's constant is an irrational decimal number formed by concatenating base-10 positive integers. (https://en.wikipedia.org/wiki/Champernowne_constant)

Given an input of a positive integer, n, this program will return the nth digit of Champernowne's constant.

Example:
input = 12
output = 1
(The 12th digit of 0.12345678910111213... is "1")

![System diagram.](/SWE%20API%20Diagram.png)

Max number of threads in multithreaded implementation is 4.

Running the networking calls (in vscode):
1. Run RunJobClient.java in vscode
2. Copy the command in terminal
3. Add arguments onto the command
4. Run DataStoreServer.java
5. Run NetworkServer.java
6. Enter the command