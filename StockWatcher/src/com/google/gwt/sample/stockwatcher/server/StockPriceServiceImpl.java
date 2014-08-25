package com.google.gwt.sample.stockwatcher.server;

import java.util.Random;

import com.google.gwt.sample.stockwatcher.client.DelistedException;
import com.google.gwt.sample.stockwatcher.client.StockPrice;
import com.google.gwt.sample.stockwatcher.client.StockPriceService;
import com.google.gwt.sample.stockwatcher.client.StockPriceServiceAsync;
import com.google.gwt.sample.stockwatcher.shared.StockConstants;
import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

/**
 * The server side implementation of the {@link StockPriceService}.
 *
 * In order to define your RPC interface, you need to write three components:
 *
 * <ol>
 *
 * <li>
 * Define an interface ({@link StockPriceService}) for your service that extends
 * {@link RemoteService} and lists all your RPC methods.</li>
 *
 * <li>Create a class ({@link StockPriceServiceImpl}) that extends
 * {@link RemoteServiceServlet} and implements the interface you created above.</li>
 *
 * <li>Define an asynchronous interface ({@link StockPriceServiceAsync}) to your
 * service to be called from the client-side code.</li>
 *
 * </ol>
 *
 * <br/>
 * A service implementation must extend RemoteServiceServlet and must implement
 * the associated service interface. Notice that the service implementation does
 * not implement the asynchronous version of the service interface. Every
 * service implementation is ultimately a servlet, but rather than extending
 * HttpServlet, it extends RemoteServiceServlet instead. RemoteServiceServlet
 * automatically handles serialization of the data being passed between the
 * client and the server and invoking the intended method in your service
 * implementation. <br/>
 * <br/>
 * http://www.gwtproject.org/doc/latest/tutorial/images/AnatomyOfServices.png
 *
 * @author mckelvym
 * @since Aug 25, 2014
 *
 */
public class StockPriceServiceImpl extends RemoteServiceServlet implements
		StockPriceService
{
	/**
	 * @since Aug 22, 2014
	 */
	private static final long	serialVersionUID	= 1L;

	@Override
	public StockPrice[] getPrices(final String[] symbols)
			throws DelistedException
	{
		/**
		 * Generate a random price and random change.
		 */
		final Random rnd = new Random();

		final StockPrice[] prices = new StockPrice[symbols.length];
		for (int i = 0; i < symbols.length; i++)
		{
			final String symbol = symbols[i];
			if (symbol.equals(StockConstants.DELISTED_SYMBOL))
			{
				throw new DelistedException(symbol);
			}

			final double price = rnd.nextDouble() * StockConstants.MAX_PRICE;
			final double change = price * StockConstants.MAX_PRICE_CHANGE
					* (rnd.nextDouble() * 2f - 1f);

			prices[i] = new StockPrice(symbol, price, change);
		}

		return prices;
	}
}