package com.google.gwt.sample.stockwatcher.server;

import java.util.Random;

import com.google.gwt.sample.stockwatcher.client.DelistedException;
import com.google.gwt.sample.stockwatcher.client.StockPrice;
import com.google.gwt.sample.stockwatcher.client.StockPriceService;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

public class StockPriceServiceImpl extends RemoteServiceServlet implements
		StockPriceService
{
	private static final double	MAX_PRICE			= 100.0;				// $100.00
	private static final double	MAX_PRICE_CHANGE	= 0.02;				// +/-
																			// 2%
	/**
	 * @see #get TODO
	 * @since Aug 22, 2014
	 */
	private static final long	serialVersionUID	= 4192379456341403664L;

	@Override
	public StockPrice[] getPrices(final String[] symbols)
			throws DelistedException
	{
		final Random rnd = new Random();

		final StockPrice[] prices = new StockPrice[symbols.length];
		for (int i = 0; i < symbols.length; i++)
		{
			if (symbols[i].equals("ERR"))
			{
				throw new DelistedException("ERR");
			}

			final double price = rnd.nextDouble() * MAX_PRICE;
			final double change = price * MAX_PRICE_CHANGE
					* (rnd.nextDouble() * 2f - 1f);

			prices[i] = new StockPrice(symbols[i], price, change);
		}

		return prices;
	}
}