# Sprint 2018 Week 06 writeup

## Activities

* SERPItemsActivity
	
	**Bugs:**
	
	* Item images dissapear when scrolled down and back up (done)
	* When clicked on "sort options" while serp is loading user gets back on green loading screen and then nothing happens (done)
	* "Shipping from" filter doesn't affect serp (done)
	* When clocked "back arrow" on sort order user gets back on green loading screen and then nothing happens (done)
	* Item cards should have square item image (send sqare items)
	* Fix title and description font colors and bottom margin (done)
	* Item card should be excactly as on design mockup: add shadows, scoll bar should be on right bottom of screen, not card container (done)

	**TODO:**

	* Remove review count (1000+) (done)

* ActivityStoreItem
	
	**Bugs:**
		
	* App bar should be on top with item name as on design mockup (done)
	* Font face and color should be as on mockup (done)
	* Shipping method selection and package time should be as on mockup (done)
	* No Select Package (package ont selected) text on buttons (not find)
	
	**TODO:**
		
	* Implement shadows as on mockup (done)
	* "0% off", "shipping to your country" and review count (done)
	
* ActivityPurchase 
	
	**TODO:**

	* Remove "By registering you are agree to ..." (done)
	* Continue button should be attached to bottom of screen (done)
	* Implement shadows as on mockup (done)
	* Clicking "shipping" from currency tab doesn't gets user back. (done)
	* No validation of fields on Shipping (done)
	* Implement view according to a design (gray BG, while header, segments have (done) shadows)
	* Activity should have proper title (done)

* ActivityPayment
	
	* CONFIRM button in payment history logic: if status is COMPLETED (fix)
	* Add shadows, fix font size on headers (done)

* ActivityWallet
	
	* Implement layout from a design document (background color, borders and headers) (done)

* ActivitySettings
	
	* Implement layout from a design document (background color, borders and headers) (done)
	* App Masquearade does not work (done)

* Application Menu

	* Remove Messages button (done)
	* Remove Profile button, insted get user to settings on click on avatar (done)

	* Toaster button to lanuch this menu should be on:

		* ActivityStoreItem (not good idea)
		* SERPItemsActivity (done)
		* ActivityPayment (not good idea)
		* ActivityPayments (done)
		* ActivityWallet (done)
		* ActivitySettings (done)

		All other views should have standard back button (done)

## Other

* All ProgressBars should be of same design "green, clockwise, 42 dp, center of screen" (done)
