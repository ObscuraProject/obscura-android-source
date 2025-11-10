# Sprint 2018 Week 02

## Sprint Writeup 2018-52 Review

* You have ```market.free.tochka.Api.Client``` and ```market.free.tochka.Api.Api``` with duplicate functions. Either merge them to ```market.free.tochka.Api.Client``` or sublcass ```market.free.tochka.Api.TochkaClient``` from ```market.free.tochka.Api.Client```. The catch here is that ```market.free.tochka.Api.Client``` implements a secure over-tor HTTP-client ```StrongBuilder.Callback<OkHttpClient>```. Fore sake of brevity keep all Tor-HTTP logic and API methods there! (в процессе, так как не все методы есть)

## Coding Conventions

* Java uses camelCase notation. Use it instead of lower_case_notation! (идет по ходу адаптации кода)
* Elements in Layouts should follow control_name_object_field notation. For example, if TextView displays itemName field of a model, it should be named tv_item_name (делаю по ходу активити)

## Documentation

* Use docstrings to describe classes you create
* Describe architecture overview in README.md Example: http://qxklmrhx7qkzais6.onion/Tochka/tochka-mobile-app-playground

## Activities

* ActivityMain
	* Rename to SERPItemsActivity (готово)
	* Utilize RecyclerView pattern. Use CardView as basis for SerpItemFragment layout. Refer to http://qxklmrhx7qkzais6.onion/Tochka/tochka-mobile-app-playground for sample implementation (код перенесен, проверен, но есть недочеты, пока разбираюсь)
	* Implement caching image downloader, via which you will download all image ressources used in app. (сделан но свой)
	* Move Sort button to app menu on top right, move sort button to that menu. (сделано)
	* Test for usability. First concern is that view should preserve it's state if underlying data hasn't change. No re-loading upon menu item naviation or transitioning from filters. (оптимизировано)
* ActivityFilter
	* Reset menu shourt reset all filters. This is currently broken. (сделано)
* ActivityDeal
	* Rename to ActivityStoreItem (сделано)
	* Port Layout from Figma (сделано)
	* Implement view (сделано)
* ActivityPayments
	* Port Layout from Figma (сделано)
	* Implement view (сделано)
* ActivityPayment
	* Port Layout from Figma (сделано, есть недочеты по верстке)
	* Implement view, 1-st first tab (сделано, есть но логика не рабочая)

## Architecture

* Research AndroidJetPack and Design Patterns: ViewModel and LiveData. Provide an writeup how to apply these patterns to current application architecture. (сделано)

