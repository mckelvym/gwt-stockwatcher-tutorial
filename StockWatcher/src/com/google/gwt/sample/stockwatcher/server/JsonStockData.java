package com.google.gwt.sample.stockwatcher.server;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gwt.sample.stockwatcher.shared.StockConstants;

/**
 * To serve up hypothetical stock quotes in JSON format, the embedded servlet
 * container (Jetty) is used serve the data. This class is added to the server
 * directory of the project and reference the servlet in the web application
 * deployment descriptor (web.xml).
 *
 * The embedded servlet container (Jetty) can host the servlet that generates
 * the stock data in JSON format.
 *
 * To set this up, add <servlet> and <servlet-mapping> elements to the web
 * application deployment descriptor (web.xml) and point to JsonStockData.
 *
 *
 * http://localhost:8888/stockwatcher/stockPricesJSON?q=ABC+DEF
 *
 * @author mckelvym
 * @since Aug 22, 2014
 */
public class JsonStockData extends HttpServlet
{
	/**
	 * @since Aug 25, 2014
	 */
	private static final long	serialVersionUID	= 1L;

	@Override
	protected void doGet(final HttpServletRequest p_Request,
			final HttpServletResponse p_Response) throws ServletException,
			IOException
	{
		/**
		 * Generate a random price and random change.
		 */
		final Random rnd = new Random();

		final PrintWriter out = p_Response.getWriter();
		out.println('[');
		final String[] stockSymbols = p_Request.getParameter("q").split(" ");
		boolean firstSymbol = true;
		for (final String symbol : stockSymbols)
		{
			if (symbol.equals(StockConstants.DELISTED_SYMBOL))
			{
				continue;
			}
			final double price = rnd.nextDouble() * StockConstants.MAX_PRICE;
			final double change = price * StockConstants.MAX_PRICE_CHANGE
					* (rnd.nextDouble() * 2f - 1f);

			if (firstSymbol)
			{
				firstSymbol = false;
			}
			else
			{
				out.println("  ,");
			}
			out.println("  {");
			out.print("    \"symbol\": \"");
			out.print(symbol);
			out.println("\",");
			out.print("    \"price\": ");
			out.print(price);
			out.println(',');
			out.print("    \"change\": ");
			out.println(change);
			out.println("  }");
		}
		out.println(']');
		out.flush();
		out.close();
	}

}