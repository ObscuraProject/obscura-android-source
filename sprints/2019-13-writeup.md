# Sprint 2018 Week 12 Sprint

## Activities

* Menu
	
	**TODO:**

	* Add horizontal menu on all views (bottom buttons) with items from side menu. Keep side menu for profile and future items (done)	

* ActivityAuth

	**TODO:**

	* Change "T * OCHKA" -> "T • C H K A" (done)
	* Remove green leafs background image (done)
	* User should be redirected to ActivityIndex after register, not ActivitySerp (done)

* ActivityIndex

	**TODO:**

	* Change "Drugs category" -> "Category" (done)
	* Add "Domestic" option [v] next to "Shipping to" (done)
	* "Shipping to" should be on 1 line with "domestic" (done)
	* Shipping to should be autocomplete with all country list (will add in API) (done)

* ActivityItem
	
	**TODO:**

	* Activity should have normal non-collapsible title (done)
	* Image picture should load asynchronously  (done,main picture load from chacke, other asynchronously)
	* Space between Shipping option and Package should be less (refer to design) (done)
	* If item has no reviews, review block should be removed (now it shows gray line) (done)

* ActivityPurchase

	**TODO:**

	* View should request it's data every 30 seconds in case if new chat messages added or payment status is udpated (done)

## Code 

* One single API client (done)
* Test on refactored code (at least basic coverage)
* NO JSON parsing in activities (done,but need on any activity use)
* Document design desicions
* Overall testing and code quality (sprint focus)
