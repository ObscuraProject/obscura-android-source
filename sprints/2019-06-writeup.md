# Sprint 2018 Week 06

## Activities

* SERPItemsActivity
	
	**Bugs:**
		
	* "Shipping From", "Shipping To", "Category" filters do not work on SERPItemsActivity (fixed)

* ActivityStoreItem
	
	**Bugs:**
		
	* Application exits when back is pressed when data is loading (or tor connection to site is lost. Handle with toaster not app crash) (fixed)
	
	**TODO:**
		
	* Remove "clock" background image when activity is loading (maked)
	* Complete activity design according to figma design:

		* Image no top should be square ratio (maked with bugs, need detect width device)
		* Shadows behind white elements (maked)
		* Price on secondary lables on package type and delivery type (not maked, in search)
	
* ActivityPurchase 
	
	**TODO:**

	* Complete according to design (seconady labels of grey color) (maked)

* ActivityPayment

	**TODO:**
	
	* Complete "chat" tab (maked)
	* Complete "review" tab (not in fig file)
	* CONFIRM button in payment history logic: status is COMPLETED (maked)

* ActivityWallet
	
	* Implement layout from a design document (maked)

* ActivitySettings
	
	* Implement layout from a design document (maked)

* Application Menu

	* Remove Feedback item (maked)
	* Toaster button to lanuch this menu should be on:

		* ActivityStoreItem
		* SERPItemsActivity
		* ActivityPayment
		* ActivityPayments
		* ActivityWallet
		* ActivitySettings

		All other views should have standard back button (move to next sprints, need write logics)

## Bugs

* All ProgressBars should be of same design "green, clockwise" (maked)
