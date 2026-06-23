#include <iostream>
#include <thread>
#include <vector>
#include <mutex>
#include <chrono>

// Using standard namespace so we don't have to type std:: everywhere
using namespace std;

// This is our shared pool of tickets
int availableTickets = 5; 

// This is our padlock (Mutex) to protect the tickets
mutex ticketMutex; 

// This is the function that each customer (Thread) will run
void bookTicket(int customerId) {
    
    // --- THE CRITICAL SECTION START ---
    // We lock the door here. Only ONE customer can pass this line at a time.
    ticketMutex.lock(); 
    
    cout << "[INFO] Customer " << customerId << " is checking ticket availability..." << endl;
    
    // Simulate a tiny network delay (like processing a payment for 100 milliseconds)
    this_thread::sleep_for(chrono::milliseconds(100));

    if (availableTickets > 0) {
        // Atomic Validation: Safe to book because we hold the lock!
        availableTickets--; 
        cout << "[SUCCESS] Customer " << customerId << " successfully booked a ticket!" << endl;
        cout << "          Tickets remaining: " << availableTickets << endl;
    } else {
        // The lock kept this user waiting until tickets ran out
        cout << "[FAILED] Customer " << customerId << " tried to book, but tickets are SOLD OUT!" << endl;
    }

    // We are done! Open the padlock so the next person in line can look
    ticketMutex.unlock();
    // --- THE CRITICAL SECTION END ---
}

int main() {
    cout << "--- Starting the Ticket Booking Simulator ---" << endl;

    // We will simulate 10 customers trying to book at the same time
    vector<thread> customers;

    // Create 10 parallel threads (customers)
    for (int i = 1; i <= 10; i++) {
        customers.push_back(thread(bookTicket, i));
    }

    // Wait for all 10 customers to finish their attempts before closing the program
    for (auto& t : customers) {
        t.join();
    }

    cout << "--- Simulation Finished. All threads closed safely. ---" << endl;
    return 0;
}