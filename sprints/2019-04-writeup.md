# Sprint 2019 Week 04 Writeup

## Activities

* SERPItemsActivity
	
	Bugs:
		* Pager once loaded scrolls items to top (fixed but have bugs)
		* Once paged items loaded images disappear (fixed but have bugs)
		* If filters invoked and none parameters changed, and user presses "apply" serp loads once again (OR app uses no parameters on initial load and displays last entered paramaters on filter) (fixed)
	
	TODO:
		* Add ProgressBar to SERPItemActivity (finished)
* ActivityStoreItem
	
	**Bugs:**
		
	* @User instead of storename and reviews (finished)
	* No store and review user avatar (finished)
	* One review instead of list of reviews (finished)
	* Back Arrow on Activity Menu (Top Left) closes the application after user goes to purchase and then presses phone back button. Remove Back Buttons from activity in favor of toaster menu button. (finished)
	
	**TODO:**
		
	* Implement view according to a design: Image Height, Arrows on Package Type, Package and Shipping, Avatars, Ratings, Dynamic Pricing next to "Purchase Button".
	
	![image-actual](http://qxklmrhx7qkzais6.onion/Tochka/tochka-mobile-app-android/raw/master/sprints/2019-04/item-detail-implementation.png "Actual")
	
	![image-design](http://qxklmrhx7qkzais6.onion/Tochka/tochka-mobile-app-android/raw/master/sprints/2019-04/item-details-design.png "Design") (finished)

* ActivityStoreItem 
	
	* Doesn't purchase anything. Implement correct logic. (finished)
	* Rename to ActivityPurchase (finished)

* ActivityPayments
	
	* Implement layout from a design document (finished)

* ActivityWallet
	
	* Implement layout from a design document (finished but only tabs, not have design)

* ActivitySettings
	
	* Implement layout from a design document (finished but only tabs, not have design)

* Ohter fixes

1. fix back button
2. fix close app when moving to activity
3. optimized speed load data
4. simple fix (design and code)
5. remove old code
6. add save position after come back to serp
