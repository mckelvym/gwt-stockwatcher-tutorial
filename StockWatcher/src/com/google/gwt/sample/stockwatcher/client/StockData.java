package com.google.gwt.sample.stockwatcher.client;

import com.google.gwt.core.client.JavaScriptObject;

/**
 * Represents a stock ticker, its price, and its latest change. JSON / JSNI
 * version.
 *
 * (1) StockData is a subclass of JavaScriptObject, a marker type that GWT uses
 * to denote JavaScript objects. JavaScriptObject gets special treatment from
 * the GWT compiler and development mode code server. Its purpose is to provide
 * an opaque representation of native JavaScript objects to Java code.
 *
 * (2) Overlay types always have protected, zero-argument constructors.
 *
 * (3) Typically methods on overlay types are JSNI. These getters directly
 * access the JSON fields you know exist. By design, all methods on overlay
 * types are final and private; thus every method is statically resolvable by
 * the compiler, so there is no need for dynamic dispatch at runtime.
 *
 * (4) However, methods on overlay types are not required to be JSNI. Just as
 * you did in the StockPrice class, you calculate the change percentage based on
 * the price and change values.
 *
 * Benefits of using overlay types
 *
 * Using an overlay type creates a normal looking Java type that you can
 * interact with using code completion, refactoring, and compile-time checking.
 * Yet, you also have the flexibility of interacting with arbitrary JavaScript
 * objects, which makes it simpler to access JSON services using RequestBuilder
 *
 * GWT now understands that any instance of StockData is a true JavaScript
 * object that comes from outside this GWT module. You can interact with it
 * exactly as it exists in JavaScript. In this example, you can access directly
 * the JSON fields you know exist: this.Price and this.Change.
 *
 * Because the methods on overlay types can be statically resolved by the GWT
 * compiler, they are candidates for automatic inlining. Inlined code runs
 * significantly faster. This makes it possible for the GWT compiler to create
 * highly-optimized JavaScript for your application's client-side code.
 *
 * @author mckelvym
 * @since Aug 22, 2014
 *
 */
class StockData extends JavaScriptObject
{
	/**
	 * Overlay types always have protected, zero argument constructors.
	 *
	 * @since Aug 25, 2014
	 */
	protected StockData()
	{
	}

	/**
	 * Get the change value. JSNI method. When the client-side code is compiled
	 * to JavaScript, the Java methods are replaced with the JavaScript exactly
	 * as you write it inside the tokens.
	 *
	 * @return the change value
	 * @since Aug 25, 2014
	 */
	public final native double getChange() /*-{
		return this.change;
	}-*/;

	/**
	 * Get the change percent.
	 *
	 * <b>Note</b>: Non-JSNI method to return change percentage.
	 *
	 * @return the change percent
	 * @since Aug 25, 2014
	 */
	public final double getChangePercent()
	{
		return 100.0 * getChange() / getPrice();
	}

	/**
	 * Get the last price. JSNI method. When the client-side code is compiled to
	 * JavaScript, the Java methods are replaced with the JavaScript exactly as
	 * you write it inside the tokens.
	 *
	 * @return the last price
	 * @since Aug 25, 2014
	 */
	public final native double getPrice() /*-{
		return this.price;
	}-*/;

	/**
	 * Get the symbol. JSNI method. When the client-side code is compiled to
	 * JavaScript, the Java methods are replaced with the JavaScript exactly as
	 * you write it inside the tokens.
	 *
	 * @return the symbol
	 * @since Aug 25, 2014
	 */
	public final native String getSymbol() /*-{
		return this.symbol;
	}-*/;
}