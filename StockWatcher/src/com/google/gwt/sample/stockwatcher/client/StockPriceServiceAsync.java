package com.google.gwt.sample.stockwatcher.client;

import com.google.gwt.sample.stockwatcher.server.StockPriceServiceImpl;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

/**
 * The asynchronous callback parameter used by the service interface.
 *
 * It must have the same name as the service interface, appended with Async (for
 * example, StockPriceServiceAsync). It must be located in the same package as
 * the service interface. Each method must have the same name and signature as
 * in the service interface with an important difference: the method has no
 * return type and the last parameter is an AsyncCallback object.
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
public interface StockPriceServiceAsync
{

	/**
	 *
	 * @see com.google.gwt.sample.stockwatcher.client.StockPriceService#getPrices(java.lang.String[])
	 */
	void getPrices(String[] symbols, AsyncCallback<StockPrice[]> callback);

}
