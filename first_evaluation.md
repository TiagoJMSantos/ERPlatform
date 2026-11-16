# To-do List — ERPlatform Intermediate Delivery

## General Features

- [IN PROGRESS] Implement both `ERP` and `ERPManager` classes;
- [X] Implement the reading, interpretation and in-memory representation of the text file specified by the `import` property, including the required `core` classes.
- [IN PROGRESS] Fully implement the **Open** and **Save** options in the main menu.
- [ ] Implement the opening of the different data management and consultation submenus.
- [ ] Fully implement the **Show current date** and **Advance current date** options.

## Company Management Menu

- [X] Create the `Company` class.
- [X] Create the class responsible for storing company inventory product details.
- [X] Implement the **Register company** operation.
- [X] Ensure that the **Show company** and **Show companies** operations work correctly.
- [X] Implement the **Change product inventory** operation.
- [X] Implement the **Show company products** operation.

## Product Management Menu

- [X] Create the `Product` class.
- [X] Implement the **Register product** operation.
- [X] Implement the **Show product** operation.
- [X] Implement the **Show products** operation.
- [ ] Implement the **Search** operation.
- Things to Consider:
     - Maybe change the way products are organized and remove the NavigableMaps of category, origin and name...
     - Maybe adding again the class SearchCriterion makes the code more extensible but also makes it slower?
     - Adding SearchCriterion makes code search for more criteria like price, deliveryDate, etc...

## Customer Management Menu

- [X] Create the `Client` class.
- [X] Implement the **Register customer** operation.
- [X] Implement the **Show customer** operation.
- [X] Implement the **Show customers** operation.

## Purchase Management Menu

- [ ] Implement both `Basket` and `Purchase` classes;
- [ ] Implement the **Make purchase** operation.
- [ ] Allow the basket menu to be opened during the purchase process.

## Reviewing
- [ ] Analyze code and check if there are more exceptions to throw;