package com.google.gwt.sample.stockwatcher.client;

import com.google.gwt.sample.stockwatcher.server.StockPriceServiceImpl;
import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

/**
 * The service interface that the client will call on the server.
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
 * br/><br/>
 * Notice the @RemoteServiceRelativePath annotation. This associates the service
 * with a default path relative to the module base URL.
 *
 * @author mckelvym
 * @since Aug 25, 2014
 *
 */
@RemoteServiceRelativePath("stockPrices")
public interface StockPriceService extends RemoteService
{
	/**
	 * Service to retrieve an array of {@link StockPrice} given an array of
	 * symbols.
	 *
	 * @param p_Symbols
	 *            the symbols to lookup
	 * @return the corresponding {@link StockPrice} array for the symbols
	 *         provided
	 * @throws DelistedException
	 *             a symbol has been delisted
	 * @since Aug 25, 2014
	 */
	StockPrice[] getPrices(String[] p_Symbols) throws DelistedException;
}