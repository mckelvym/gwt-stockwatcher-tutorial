package com.google.gwt.sample.stockwatcher.client;

import java.io.Serializable;

/**
 * This is a custom exception for when a stock has been delisted.
 *
 * Note on serialization: Immutable objects are an easy yet powerful way to
 * leverage some of the advantages of functional programming languages when
 * writing plain old java. Such immutable objects declare all their attributes
 * as final and are therewith protected from unforeseen state changes and
 * side-effects. However, unfortunately the GWT RPC mechanism has problems in
 * dealing with immutable objects. In particular, GWT RPC does not consider
 * final attributes in serialization and deserialization of objects.
 *
 * @author mckelvym
 * @since Aug 25, 2014
 *
 */
public class DelistedException extends Exception implements Serializable
{

	/**
	 * @since Aug 25, 2014
	 */
	private static final long	serialVersionUID	= 1L;

	/**
	 * The symbol that has been delisted.
	 *
	 * @since Aug 25, 2014
	 */
	private String				m_Symbol;

	/**
	 * No symbol specified
	 *
	 * @since Aug 25, 2014
	 */
	protected DelistedException()
	{
	}

	/**
	 * Set the symbol that was delisted.
	 *
	 * @param p_Symbol
	 *            the symbol that was delisted
	 * @since Aug 25, 2014
	 */
	public DelistedException(final String p_Symbol)
	{
		m_Symbol = p_Symbol;
	}

	/**
	 * Get the symbol that was delisted
	 *
	 * @return the symbol that was delisted
	 * @since Aug 25, 2014
	 */
	public String getSymbol()
	{
		return m_Symbol;
	}
}