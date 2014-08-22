package com.google.gwt.sample.stockwatcher.client;

import java.io.Serializable;

public class StockPrice implements Serializable
{

	/**
	 * @see #get TODO
	 * @since Aug 22, 2014
	 */
	private static final long	serialVersionUID	= 6920472853042767550L;
	private double				change;
	private double				price;
	private String				symbol;

	public StockPrice()
	{
	}

	public StockPrice(final String symbol, final double price,
			final double change)
	{
		this.symbol = symbol;
		this.price = price;
		this.change = change;
	}

	public double getChange()
	{
		return this.change;
	}

	public double getChangePercent()
	{
		return 100.0 * this.change / this.price;
	}

	public double getPrice()
	{
		return this.price;
	}

	public String getSymbol()
	{
		return this.symbol;
	}

	public void setChange(final double change)
	{
		this.change = change;
	}

	public void setPrice(final double price)
	{
		this.price = price;
	}

	public void setSymbol(final String symbol)
	{
		this.symbol = symbol;
	}
}
