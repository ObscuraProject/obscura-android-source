# Sprint 2018 Week 11 Writeup

## Activities

* SERPItemsActivity
	
	**Bugs:**
	
	* Changing sort order doesn't change serp results (change to online and then back to popularity to get same results as "online") (done)
	* API serp resuslts should be cacheable for 15 minutes (clicking "back" after going to item from serp shouldn' show loading as first time) (done, setup in config)
	* Item cards should have square item image (this is problem with send you)
	* Fix title and description font colors and bottom margin (done)
	* Filter design should be exactly as on mockup (sliding menu from right) (android dont have right menu, rejected)

* ActivityStoreItem
	
	**Bugs:**
		
	* Address line 1 (Optional) is required in validation (done)
	* Step 2 should be 'Ethereum', 'Bitcoin'; remove 'Bitcoin Cash' (done)
	* Font face and color should be as on mockup (done)
	* Shipping method selection and package type labels should be as on mockup (done)
	* No "Select Package / package not selected" text on buttons	 (done)
	
* ActivityPurchase 
	
	**TODO:**

	* Remove "By registering you are agree to ..." (d0ne)
	* Continue button should be attached to bottom of screen (on first windows this is not imposible, done on next windows)
	* Implement shadows as on mockup (done)
	* Clicking "shipping" from currency tab doesn't gets user back.  (done)
	* No validation of fields on Shipping (done)
	* Implement view according to a design (gray BG, while header, segments have shadows) (done)
	* Activity should have proper title (done)

	Check app and design diff

	![image-design](http://qxklmrhx7qkzais6.onion/Tochka/tochka-mobile-app-android/raw/master/screenshots/2019-11-screen-checkout-app.png "App") (done)

	vs

	![image-design](http://qxklmrhx7qkzais6.onion/Tochka/tochka-mobile-app-android/raw/master/screenshots/2019-11-screen-checkout-design.png "Design") (d0ne)

* ActivityPayments

	**Bugs:**
	
	* Empty list (done)

* ActivityWallet

	**Bugs:**
	
	* Activity not matching design

	![image-design](http://qxklmrhx7qkzais6.onion/Tochka/tochka-mobile-app-android/raw/master/screenshots/2019-11-wallet-app.png "App") (d0ne)

	**TODO:**

	* Each wallet should have "back" button, leading to Wallet Activity (d0ne)

* ActivitySettings

	**Bugs:**

	* Unable to navigate to settings activity from activities other than Markeplace (done)
	* Popup titles should be exactly as thier lables (now label says Password and popup "Pass") (done)
	* Password should have "old password", "new password", "repeat password" (done)
	* Bitcoin and Ethereum auto-withdrawals should have regexp validation (done)
	* 2-Fa should be visible only if PGP key is set (done)
	* 2-FA and app masquerade should be "(o)", "( )" options, not drop-down (done)
	
	* Implement layout from a design document (background color, borders and headers) (done)
	* App Masquearade does not work (done)

* Activity Index
	
	* Implement Index Activity (see screenshot) (done)

	![image-design](http://qxklmrhx7qkzais6.onion/Tochka/tochka-mobile-app-android/raw/master/screenshots/2019-11-index-page.png "Design Index Activity")

* Activity Categories

	* Implement ItemCategories Activity (done)
	* Categories are limited only to "drugs" and "mail delivry type" (done)
	* Category images will be added later (done)

	![image-design](http://qxklmrhx7qkzais6.onion/Tochka/tochka-mobile-app-android/raw/master/screenshots/2019-11-categories.png "Design Categories")
