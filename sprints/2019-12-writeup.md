# Sprint 2019 Week 12 Sprint writeup

## Activities

* ActivityIndex

	**TODO:**

	* Change "T * OCHKA" -> "T • C H K A" (done)
	* Change "Drugs category" -> "Category" (done)
	* Add "Domestic" option [v] next to "Shipping to" (done)
	
* ActivityCategories

	**TODO:**

	* Add images from API (done)
	* Implement Categoeries API Call (done)
	
	**Bugs:**
		
	* Changint top category shouldn't be slow. Currently there is 2 sec lag (done)

* ActivitySERP
	
	**TODO:**

	* Image Container should have rounded corners (done)
	* Font color of title and description should be Gray, not Black (done)
	* USD Price text should have twice the font size of title (done)
	* Bottom padding of card should be equal to top padding (done)
	* Vendor name not bold, nut black (done)
	* If priceFrom and priceTo match show 1 price (now 100-100 USD, should be 100 USD) (done)
	* Remove sorting options (done)
	* Remove filter, add "back button" leading to ActivityIndex (done)

	
* ActivityPurchase 
	
	**TODO:**

	* Activity should have normal non-collapsible title (dont understand)
	* Image picture should load asynchronously  (done)

	* Add gray line btwn steps as on design (same on setting activity)  (done)
	* Vertical line on step 3 should be gray, not black (done)
	* Shipping address should be sent to API (check update API) (done)
	
	**Bugs:**

	* Select Shipping option should show not "mail" but vendor shipping option (that is added to price lately and sent to API). Example: yourfines shipping options: http://tochka3evlj3sxdv.onion/store/yourfinest?section=shipping_options, app shows "mail" (done)
	* Show only top 3 reviews, don't cut review render (done)

* ActivityPayments

	**Bugs:**
	
	* Vendor rating shows 0/0+ (wait you)

* ActivityPayments

	**TODO:**

	* Remove "Review tab" (done)
	* Update "Chat tab" design (done)

* ActivityWallet

	**TODO:**

	* All wallet addresses should be selectable (wallets, payments) (done)
	* Add wallet balance to usd conversion (currency API call) (done)

## Code 

**I'll add items here, not final list**

* One single API client
* NO JSON parsing in activities
