package com.google.gwt.sample.stockwatcher.client;

import java.io.Serializable;

/**
 * Represents a stock ticker, its price, and its latest change. GWT RPC version.
 *
 * A class is serializable if it meets these three requirements:
 *
 * 1. It implements either Java Serializable or GWT IsSerializable interface,
 * either directly, or because it derives from a superclass that does.
 *
 * 2. Its non-final, non-transient instance fields are themselves serializable,
 * and
 *
 * 3. It has a default (zero argument) constructor with any access modifier
 * (e.g. private Foo(){} will work)
 *
 * GWT RPC does not consider final fields in serialization and deserialization
 * of objects. We can minimize mutability by not providing mutator methods.
 *
 * @author mckelvym
 * @since Aug 25, 2014
 *
 */
public class StockPrice implements Serializable
{

	/**
	 * @since Aug 22, 2014
	 */
	private static final long	serialVersionUID	= 1L;

	/**
	 * @see #getChange()
	 * @since Aug 25, 2014
	 */
	private double				m_Change;
	/**
	 * @see #getPrice()
	 * @since Aug 25, 2014
	 */
	private double				m_Price;
	/**
	 * @see #getSymbol()
	 * @since Aug 25, 2014
	 */
	private String				m_Symbol;

	/**
	 * @since Aug 25, 2014
	 */
	protected StockPrice()
	{
	}

	/**
	 * Create the new ticker
	 *
	 * @param p_Symbol
	 *            the ticker symbol
	 * @param p_Price
	 *            the latest price
	 * @param p_Change
	 *            the latest change
	 * @since Aug 25, 2014
	 */
	public StockPrice(final String p_Symbol, final double p_Price,
			final double p_Change)
	{
		m_Symbol = p_Symbol;
		m_Price = p_Price;
		m_Change = p_Change;
	}

	/**
	 * Get the change value
	 *
	 * @return the change value
	 * @since Aug 25, 2014
	 */
	public double getChange()
	{
		return m_Change;
	}

	/**
	 * Get the change percent
	 *
	 * @return the change percent
	 * @since Aug 25, 2014
	 */
	public double getChangePercent()
	{
		return 100.0 * m_Change / m_Price;
	}

	/**
	 * Get the last price
	 *
	 * @return the last price
	 * @since Aug 25, 2014
	 */
	public double getPrice()
	{
		return m_Price;
	}

	/**
	 * Get the symbol
	 *
	 * @return the symbol
	 * @since Aug 25, 2014
	 */
	public String getSymbol()
	{
		return m_Symbol;
	}

}
