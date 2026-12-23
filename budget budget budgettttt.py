from builtins import print


budget = float(input("Enter monthly budget: "))
print("Your budget is:", budget)

expenses = []   # use list instead of tuple
total_spent = 0

while True:
    print("\n1. Add expense \n2. View expenses \n3. View total spent \n4. View remaining budget \n5. Exit")
    choice = input("Enter choice (1-5): ")
    
    if choice == '1':
        desc = input("Enter expense description: ")
        amount = float(input("Enter expense amount: "))
        expenses.append((desc, amount))   # append works on list
        total_spent += amount
        print("Expense added")
    
    elif choice == '2':
        if not expenses:
            print("No expenses recorded")
        else:
            for i, (desc, amount) in enumerate(expenses, 1):
                print(f"{i}. {desc}: {amount}")
    
    elif choice == '3':
        print(f"Total spent: {total_spent}")
    
    elif choice == '4':
        remaining = budget - total_spent
        print(f"Remaining budget: {remaining}")
    
    elif choice == '5':
        print("Goodbye")
        break
    
    else:
        print("Invalid choice")