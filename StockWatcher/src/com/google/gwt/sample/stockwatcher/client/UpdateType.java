package com.google.gwt.sample.stockwatcher.client;

/**
 * The type of update being used. This is based on the tutorials provided.
 *
 * <ul>
 * <li>Client is pure Javascript code and performs everything on the
 * client-side.</li>
 *
 * <li>GWT RPC uses GWT remote procedure calls to server-side Java code.</li>
 *
 * <li>JSON uses JSNI (Javascript Native Interface) and GWT overlay types to
 * convert JSON into Javascript objects, then JSNI to bind those objects to Java
 * code. When the client-side code is compiled to JavaScript, the Java methods
 * are replaced with the JavaScript exactly as you write it inside the tokens.</li>
 * </ul>
 *
 * @author mckelvym
 * @since Aug 22, 2014
 *
 */
public enum UpdateType
{
	/**
	 * Client is pure Javascript code and performs everything on the
	 * client-side.
	 *
	 * @since Aug 25, 2014
	 */
	CLIENT,
	/**
	 * GWT RPC uses GWT remote procedure calls to server-side Java code.
	 *
	 * @since Aug 25, 2014
	 */
	GWT_RPC,
	/**
	 * JSON uses JSNI (Javascript Native Interface) and GWT overlay types to
	 * convert JSON into Javascript objects, then JSNI to bind those objects to
	 * Java code. When the client-side code is compiled to JavaScript, the Java
	 * methods are replaced with the JavaScript exactly as you write it inside
	 * the tokens.
	 *
	 * @since Aug 25, 2014
	 */
	JSON,
}
