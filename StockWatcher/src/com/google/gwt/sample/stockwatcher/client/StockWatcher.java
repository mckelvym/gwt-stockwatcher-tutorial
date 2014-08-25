package com.google.gwt.sample.stockwatcher.client;

import java.util.Date;
import java.util.Iterator;
import java.util.List;

import com.google.common.collect.Lists;
import com.google.gwt.core.client.EntryPoint;
import com.google.gwt.core.client.GWT;
import com.google.gwt.core.client.JsArray;
import com.google.gwt.core.client.JsonUtils;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.event.dom.client.KeyCodes;
import com.google.gwt.event.dom.client.KeyPressEvent;
import com.google.gwt.event.dom.client.KeyPressHandler;
import com.google.gwt.http.client.Request;
import com.google.gwt.http.client.RequestBuilder;
import com.google.gwt.http.client.RequestCallback;
import com.google.gwt.http.client.RequestException;
import com.google.gwt.http.client.Response;
import com.google.gwt.http.client.URL;
import com.google.gwt.i18n.client.DateTimeFormat;
import com.google.gwt.i18n.client.NumberFormat;
import com.google.gwt.sample.stockwatcher.shared.StockConstants;
import com.google.gwt.user.client.Random;
import com.google.gwt.user.client.Timer;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.VerticalPanel;

import de.vogella.gwt.module.model.Person;

/**
 * In the module XML file, you specify your application's entry point class. In
 * order to compile, a GWT module must specify an entry point. If a GWT module
 * has no entry point, then it can only be inherited by other modules. It is
 * possible to include other modules that have entry points specified in their
 * module XML files. If so, then your module would have multiple entry points.
 * Each entry point is executed in sequence.
 *
 * The StockWatcher class implements the GWT interface EntryPoint. It contains
 * the method onModuleLoad. Because the StockWatcher class is specified as the
 * entry point class in StockWatcher's module definition, when you launch
 * StockWatcher the onModuleLoad method is called.
 *
 * The StockWatcher class inherits functionality via other GWT modules you
 * included in StockWatcher's module definition (StockWatcher.gwt.xml). For
 * example, when building the user interface, you'll be able to include types
 * and resources from the package com.google.gwt.user.client.ui because it is
 * part of the GWT core functionality included in the GWT module
 * com.google.gwt.user.User.
 *
 * @author mckelvym
 * @since Aug 25, 2014
 *
 */
public class StockWatcher implements EntryPoint
{

	/**
	 * The URL to fetch stock updates via JSON.
	 *
	 * @since Aug 25, 2014
	 */
	private static final String		JSON_URL			= GWT.getModuleBaseURL()
																+ "stockPricesJSON?q=";

	/**
	 * Refresh interval in milliseconds
	 *
	 * @since Aug 25, 2014
	 */
	private static final int		REFRESH_INTERVAL	= 2000;

	/**
	 * The update type to demonstrate.
	 *
	 * @since Aug 22, 2014
	 */
	private static final UpdateType	UPDATE_TYPE			= UpdateType.GWT_RPC;

	private final HorizontalPanel	m_AddPanel			= new HorizontalPanel();
	private final Button			m_AddStockButton	= new Button("Add");
	private final Label				m_ErrorMsgLabel		= new Label();
	private final Label				m_LastUpdatedLabel	= new Label();
	private final VerticalPanel		m_MainPanel			= new VerticalPanel();
	private final TextBox			m_NewSymbolTextBox	= new TextBox();
	/**
	 * Create an instance of the service proxy class
	 *
	 * @since Aug 25, 2014
	 */
	private StockPriceServiceAsync	m_StockPriceSvc		= GWT.create(StockPriceService.class);
	private final FlexTable			m_StocksFlexTable	= new FlexTable();
	private final List<String>		m_StocksList		= Lists.newArrayList();

	/**
	 * Add stock to FlexTable. Executed when the user clicks the addStockButton
	 * or presses enter in the newSymbolTextBox.
	 */
	private void addStock()
	{
		final String symbol = m_NewSymbolTextBox.getText().toUpperCase().trim();
		m_NewSymbolTextBox.setFocus(true);

		/**
		 * Stock code must be between 1 and 10 chars that are numbers, letters,
		 * or dots.
		 */
		if (!symbol.matches("^[0-9a-zA-Z\\.]{1,10}$"))
		{
			Window.alert("'" + symbol + "' is not a valid symbol.");
			m_NewSymbolTextBox.selectAll();
			return;
		}

		m_NewSymbolTextBox.setText("");

		/**
		 * Don't add the stock if it's already in the table.
		 */
		if (m_StocksList.contains(symbol))
		{
			return;
		}

		/**
		 * Add the stock to the table.
		 */
		final int row = m_StocksFlexTable.getRowCount();
		m_StocksList.add(symbol);
		m_StocksFlexTable.setText(row, 0, symbol);
		m_StocksFlexTable.setWidget(row, 2, new Label());
		m_StocksFlexTable.getCellFormatter().addStyleName(row, 1,
				"watchListNumericColumn");
		m_StocksFlexTable.getCellFormatter().addStyleName(row, 2,
				"watchListNumericColumn");
		m_StocksFlexTable.getCellFormatter().addStyleName(row, 3,
				"watchListRemoveColumn");

		/**
		 * Add a button to remove this stock from the table.
		 */
		final Button removeStockButton = new Button("x");
		removeStockButton.addStyleDependentName("remove");
		removeStockButton.addClickHandler(new ClickHandler()
		{
			@Override
			public void onClick(final ClickEvent p_Event)
			{
				final int removedIndex = m_StocksList.indexOf(symbol);
				m_StocksList.remove(removedIndex);
				m_StocksFlexTable.removeRow(removedIndex + 1);
			}
		});
		m_StocksFlexTable.setWidget(row, 3, removeStockButton);

		/**
		 * Get the stock price.
		 */
		refreshWatchList();
	}

	/**
	 * If can't get JSON, display error message.
	 *
	 * @param p_Error
	 */
	private void displayError(final String p_Error)
	{
		m_ErrorMsgLabel.setText("Error: " + p_Error);
		m_ErrorMsgLabel.setVisible(true);
	}

	/**
	 * Entry point method.
	 */
	@Override
	public void onModuleLoad()
	{
		/**
		 * Demonstrate inclusion of external plug-ins
		 */
		final Person p = new Person();
		p.setFirstName("There");
		Window.alert("Hi " + p.getFirstName() + "!");

		/**
		 * Create table for stock data.
		 */
		m_StocksFlexTable.setText(0, 0, "Symbol");
		m_StocksFlexTable.setText(0, 1, "Price");
		m_StocksFlexTable.setText(0, 2, "Change");
		m_StocksFlexTable.setText(0, 3, "Remove");

		/**
		 * Add styles to elements in the stock list table.
		 */
		m_StocksFlexTable.setCellPadding(6);
		m_StocksFlexTable.getRowFormatter().addStyleName(0, "watchListHeader");
		m_StocksFlexTable.addStyleName("watchList");
		m_StocksFlexTable.getCellFormatter().addStyleName(0, 1,
				"watchListNumericColumn");
		m_StocksFlexTable.getCellFormatter().addStyleName(0, 2,
				"watchListNumericColumn");
		m_StocksFlexTable.getCellFormatter().addStyleName(0, 3,
				"watchListRemoveColumn");

		/**
		 * Assemble Add Stock panel.
		 */
		m_AddPanel.add(m_NewSymbolTextBox);
		m_AddPanel.add(m_AddStockButton);
		m_AddPanel.addStyleName("addPanel");

		/**
		 * Assemble Main panel.
		 */
		m_ErrorMsgLabel.setStyleName("errorMessage");
		m_ErrorMsgLabel.setVisible(false);

		m_MainPanel.add(m_ErrorMsgLabel);
		m_MainPanel.add(m_StocksFlexTable);
		m_MainPanel.add(m_AddPanel);
		m_MainPanel.add(m_LastUpdatedLabel);

		/**
		 * Associate the Main panel with the HTML host page.
		 */
		RootPanel.get("stockList").add(m_MainPanel);

		/**
		 * Move cursor focus to the input box.
		 *
		 */
		m_NewSymbolTextBox.setFocus(true);

		/**
		 * Setup timer to refresh list automatically.
		 */
		final Timer refreshTimer = new Timer()
		{
			@Override
			public void run()
			{
				refreshWatchList();
			}
		};
		refreshTimer.scheduleRepeating(REFRESH_INTERVAL);

		/**
		 * Listen for mouse events on the Add button.
		 */
		m_AddStockButton.addClickHandler(new ClickHandler()
		{
			@Override
			public void onClick(final ClickEvent p_Event)
			{
				addStock();
			}
		});

		/**
		 * Listen for keyboard events in the input box.
		 */
		m_NewSymbolTextBox.addKeyPressHandler(new KeyPressHandler()
		{
			@Override
			public void onKeyPress(final KeyPressEvent p_Event)
			{
				if (p_Event.getCharCode() == KeyCodes.KEY_ENTER)
				{
					addStock();
				}
			}
		});
	}

	/**
	 * Generate random stock prices.
	 */
	private void refreshWatchList()
	{
		if (UPDATE_TYPE.equals(UpdateType.JSON))
		{
			refreshWatchListJSON();
		}
		else if (UPDATE_TYPE.equals(UpdateType.GWT_RPC))
		{
			refreshWatchListGwtRpc();
		}
		else if (UPDATE_TYPE.equals(UpdateType.CLIENT))
		{
			refreshWatchListClient();
		}
	}

	/**
	 * Client-based symbol update.
	 *
	 * @since Aug 25, 2014
	 */
	private void refreshWatchListClient()
	{
		final double MAX_PRICE = StockConstants.MAX_PRICE;
		final double MAX_PRICE_CHANGE = StockConstants.MAX_PRICE_CHANGE;

		final StockPrice[] prices = new StockPrice[m_StocksList.size()];
		for (int i = 0; i < m_StocksList.size(); i++)
		{
			final String symbol = m_StocksList.get(i);
			if (symbol.equals(StockConstants.DELISTED_SYMBOL))
			{
				continue;
			}

			final double price = Random.nextDouble() * MAX_PRICE;
			final double change = price * MAX_PRICE_CHANGE
					* (Random.nextDouble() * 2.0 - 1.0);

			prices[i] = new StockPrice(symbol, price, change);
		}

		updateTable(prices);
	}

	/**
	 * Server-based GWT RPC symbol update.
	 *
	 * @since Aug 25, 2014
	 */
	private void refreshWatchListGwtRpc()
	{
		/**
		 * Initialize the service proxy.
		 */
		if (m_StockPriceSvc == null)
		{
			m_StockPriceSvc = GWT.create(StockPriceService.class);
		}

		/**
		 * Set up the callback object.
		 *
		 * When you call a remote procedure, you specify a callback method which
		 * executes when the call completes. You specify the callback method by
		 * passing an AsyncCallback object to the service proxy class.
		 */
		final AsyncCallback<StockPrice[]> callback = new AsyncCallback<StockPrice[]>()
		{
			@Override
			public void onFailure(final Throwable p_Caught)
			{
				/**
				 * If the stock code is in the list of delisted codes, display
				 * an error message.
				 */
				String details = p_Caught.getMessage();
				if (p_Caught instanceof DelistedException)
				{
					details = "Company '"
							+ ((DelistedException) p_Caught).getSymbol()
							+ "' was delisted";
				}

				m_ErrorMsgLabel.setText("Error: " + details);
				m_ErrorMsgLabel.setVisible(true);
			}

			@Override
			public void onSuccess(final StockPrice[] p_Result)
			{
				updateTable(p_Result);
			}
		};

		/**
		 * Make the call to the stock price service.
		 */
		m_StockPriceSvc
				.getPrices(m_StocksList.toArray(new String[0]), callback);
	}

	/**
	 * Server-based JSON symbol update.
	 *
	 * @since Aug 25, 2014
	 */
	private void refreshWatchListJSON()
	{
		if (m_StocksList.size() == 0)
		{
			return;
		}

		String url = JSON_URL;

		/**
		 * Append watch list stock symbols to query URL.
		 */
		final Iterator<String> iter = m_StocksList.iterator();
		while (iter.hasNext())
		{
			url += iter.next();
			if (iter.hasNext())
			{
				url += "+";
			}
		}

		url = URL.encode(url);

		/**
		 * Send request to server and catch any errors.
		 *
		 * RequestBuilder is the core class you'll need for constructing and
		 * sending HTTP requests. Its constructor has parameters for specifying
		 * the HTTP method of the request (GET, POST, etc.) and the URL (the URL
		 * utility class is handy for escaping invalid characters). Once you
		 * have a RequestBuilder object, you can use its methods to set the
		 * username, password, and timeout interval. You can also set any number
		 * of headers in the HTTP request.
		 *
		 * Once the HTTP request is ready, call the server using the
		 * sendRequest(String, RequestCallback) method. The RequestCallback
		 * argument you pass will handle the response or the error that results.
		 * When a request completes normally, your onResponseReceived(Request,
		 * Response) method is invoked. Details of the response (for example,
		 * status code, HTTP headers, and response text) can be retrieved from
		 * the Response argument. Note that the onResponseReceived(Request,
		 * Response) method is called even if the HTTP status code is something
		 * other than 200 (success). If the call does not complete normally, the
		 * onError(Request, Throwable) method gets called, with the second
		 * parameter describing the type error that occurred.
		 *
		 * As noted before, all HTTP calls in GWT are asynchronous, so the code
		 * following the call to sendRequest(String, RequestCallback) will be
		 * executed immediately, not after the server responds to the HTTP
		 * request. You can use the Request object that is returned from
		 * sendRequest(String, RequestCallback) to monitor the status of the
		 * call, and cancel it if necessary.
		 */
		final RequestBuilder builder = new RequestBuilder(RequestBuilder.GET,
				url);

		try
		{
			builder.sendRequest(null, new RequestCallback()
			{
				@Override
				public void onError(final Request p_Request,
						final Throwable p_Exception)
				{
					displayError("Couldn't retrieve JSON");
				}

				@Override
				public void onResponseReceived(final Request p_Request,
						final Response p_Response)
				{
					if (200 == p_Response.getStatusCode())
					{
						/**
						 * Once you receive the response from the server using
						 * Response.getText(), it's up to you to process it. If
						 * your response is encoded in XML or JSON, you can use
						 * the XML library and the JSON library or overlay
						 * types, respectively, to process it.
						 */
						updateTable(JsonUtils
								.<JsArray<StockData>> safeEval(p_Response
										.getText()));
					}
					else
					{
						displayError("Couldn't retrieve JSON ("
								+ p_Response.getStatusText() + ")");
					}
				}
			});
		}
		catch (final RequestException e)
		{
			displayError("Couldn't retrieve JSON");
		}
	}

	/**
	 * Update the Price and Change fields for all rows in the stock table.
	 *
	 * @param p_Prices
	 *            Stock data for all rows.
	 */
	@SuppressWarnings("deprecation")
	private void updateTable(final JsArray<StockData> p_Prices)
	{
		for (int i = 0; i < p_Prices.length(); i++)
		{
			updateTable(p_Prices.get(i));
		}

		/**
		 * Display timestamp showing last refresh.
		 */
		m_LastUpdatedLabel.setText("Last update : "
				+ DateTimeFormat.getMediumDateTimeFormat().format(new Date()));

		/**
		 * Clear any errors.
		 */
		m_ErrorMsgLabel.setVisible(false);
	}

	/**
	 * Update a single row in the stock table.
	 *
	 * @param p_Price
	 *            Stock data for a single row.
	 */
	private void updateTable(final StockData p_Price)
	{
		/**
		 * Make sure the stock is still in the stock table.
		 */
		if (!m_StocksList.contains(p_Price.getSymbol()))
		{
			return;
		}

		final int row = m_StocksList.indexOf(p_Price.getSymbol()) + 1;

		/**
		 * Format the data in the Price and Change fields.
		 */
		final String priceText = NumberFormat.getFormat("#,##0.00").format(
				p_Price.getPrice());
		final NumberFormat changeFormat = NumberFormat
				.getFormat("+#,##0.00;-#,##0.00");
		final String changeText = changeFormat.format(p_Price.getChange());
		final String changePercentText = changeFormat.format(p_Price
				.getChangePercent());

		/**
		 * Populate the Price and Change fields with new data.
		 */
		m_StocksFlexTable.setText(row, 1, priceText);
		final Label changeWidget = (Label) m_StocksFlexTable.getWidget(row, 2);
		changeWidget.setText(changeText + " (" + changePercentText + "%)");

		/**
		 * Change the color of text in the Change field based on its value.
		 */
		String changeStyleName = "noChange";
		if (p_Price.getChangePercent() < -0.1f)
		{
			changeStyleName = "negativeChange";
		}
		else if (p_Price.getChangePercent() > 0.1f)
		{
			changeStyleName = "positiveChange";
		}

		changeWidget.setStyleName(changeStyleName);
	}

	/**
	 * Update a single row in the stock table.
	 *
	 * @param p_Price
	 *            Stock data for a single row.
	 */
	private void updateTable(final StockPrice p_Price)
	{
		/**
		 * Make sure the stock is still in the stock table.
		 */
		if (!m_StocksList.contains(p_Price.getSymbol()))
		{
			return;
		}

		final int row = m_StocksList.indexOf(p_Price.getSymbol()) + 1;

		/**
		 * Format the data in the Price and Change fields.
		 */
		final String priceText = NumberFormat.getFormat("#,##0.00").format(
				p_Price.getPrice());
		final NumberFormat changeFormat = NumberFormat
				.getFormat("+#,##0.00;-#,##0.00");
		final String changeText = changeFormat.format(p_Price.getChange());
		final String changePercentText = changeFormat.format(p_Price
				.getChangePercent());

		/**
		 * Populate the Price and Change fields with new data.
		 */
		m_StocksFlexTable.setText(row, 1, priceText);
		final Label changeWidget = (Label) m_StocksFlexTable.getWidget(row, 2);
		changeWidget.setText(changeText + " (" + changePercentText + "%)");

		/**
		 * Change the color of text in the Change field based on its value.
		 */
		String changeStyleName = "noChange";
		if (p_Price.getChangePercent() < -0.1f)
		{
			changeStyleName = "negativeChange";
		}
		else if (p_Price.getChangePercent() > 0.1f)
		{
			changeStyleName = "positiveChange";
		}

		changeWidget.setStyleName(changeStyleName);
	}

	/**
	 * Update the Price and Change fields all the rows in the stock table.
	 *
	 * @param p_Prices
	 *            Stock data for all rows.
	 */
	@SuppressWarnings("deprecation")
	private void updateTable(final StockPrice[] p_Prices)
	{
		for (final StockPrice price : p_Prices)
		{
			updateTable(price);
		}

		/**
		 * Display timestamp showing last refresh.
		 */
		m_LastUpdatedLabel.setText("Last update : "
				+ DateTimeFormat.getMediumDateTimeFormat().format(new Date()));

		/**
		 * Clear any errors.
		 */
		m_ErrorMsgLabel.setVisible(false);
	}

}
