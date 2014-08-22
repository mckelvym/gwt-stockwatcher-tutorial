package com.google.gwt.sample.stockwatcher.client;

import com.google.gwt.user.client.rpc.AsyncCallback;

/**
 * TODO Describe
 *
 * @author mckelvym
 * @since Aug 22, 2014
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
