# GWT StockWatcher Tutorial

## About

GWT StockWatcher tutorial app with client-side, GWT RPC and JSON price updates, a Lars Vogel module, and Guava.

## Context

This repository has two Eclipse projects:

- [`StockWatcher`](StockWatcher): the StockWatcher application from the GWT tutorial.
- [`de.vogella.gwt.module.model`](de.vogella.gwt.module.model): a GWT module from a tutorial by Lars Vogel. It has one class, `Person`. StockWatcher uses this module.

## StockWatcher

![The StockWatcher page with one stock in the table](doc/stockwatcher.png)

StockWatcher is a web page that shows a table of stock prices. You type a stock symbol and click **Add** to add a stock to the table. The page gets new prices every 2 seconds. Each row shows the price and the change. Each row has a button that removes the stock.

The application has three methods to get the prices. The constant `UPDATE_TYPE` in [`StockWatcher.java`](StockWatcher/src/com/google/gwt/sample/stockwatcher/client/StockWatcher.java) selects the method:

- `CLIENT`: the JavaScript code in the browser makes the prices.
- `GWT_RPC`: the page gets the prices from a Java servlet with GWT RPC. This is the method in the code.
- `JSON`: the page gets the prices from a Java servlet as JSON. JSNI code and GWT overlay types change the JSON data into Java objects.

The servlets make random prices of up to 100 and changes of up to 2 percent. With GWT RPC, the symbol `ERR` causes a "delisted" error.

When the page opens, it shows the message "Hi There!". This message comes from the `Person` class of the Lars Vogel module. The list of stocks uses the `Lists` class of Guava.

The [`UpdateType`](StockWatcher/src/com/google/gwt/sample/stockwatcher/client/UpdateType.java) enum and [`StockConstants`](StockWatcher/src/com/google/gwt/sample/stockwatcher/shared/StockConstants.java) are not from the tutorial. Most of the comments are from the tutorial.

### Build and run StockWatcher

These steps use the latest release of the [GWT SDK](https://www.gwtproject.org/), Guava 17.0, and the latest Jetty 9.4 runner. The steps were tested on macOS with JDK 17, GWT 2.13.1 and Jetty 9.4.58.

Before you start:

- Install a JDK, for example [Amazon Corretto 17](https://docs.aws.amazon.com/corretto/latest/corretto-17-ug/downloads-list.html) or [Eclipse Temurin](https://adoptium.net/temurin/releases/).
- Clone this repository.

Do all the steps in the same terminal window.

1. Go to the root folder of your clone, and keep its path in a variable:

   ```sh
   REPO="$PWD"
   mkdir -p lib
   ```

2. Find the latest GWT release, then download it and extract it to the `lib` folder:

   ```sh
   GWT_VERSION=$(curl -s https://api.github.com/repos/gwtproject/gwt/releases/latest | grep -oE '"tag_name": *"[^"]+"' | cut -d'"' -f4)
   echo "GWT $GWT_VERSION"
   curl -L -o lib/gwt.zip "https://github.com/gwtproject/gwt/releases/download/$GWT_VERSION/gwt-$GWT_VERSION.zip"
   unzip -q lib/gwt.zip -d lib
   GWT="$REPO/lib/gwt-$GWT_VERSION"
   ```

   The [GWT releases page](https://github.com/gwtproject/gwt/releases) shows all the releases.

3. Download Guava 17.0 and the GWT version of Guava 17.0 from Maven Central:

   ```sh
   MAVEN=https://repo1.maven.org/maven2
   curl -L -o lib/guava.jar "$MAVEN/com/google/guava/guava/17.0/guava-17.0.jar"
   curl -L -o lib/guava-gwt.jar "$MAVEN/com/google/guava/guava-gwt/17.0/guava-gwt-17.0.jar"
   ```

   Use Guava 17.0. With Guava 20.0 and later versions, the GWT compiler cannot find the source of the annotations that Guava uses, and the compilation stops.

4. Find the latest Jetty 9.4 runner, and download it. Jetty 9.4 uses `javax.servlet`, as the servlets of StockWatcher do:

   ```sh
   JETTY_VERSION=$(curl -s "$MAVEN/org/eclipse/jetty/jetty-runner/maven-metadata.xml" | grep -oE '<version>9\.4\.[^<]+' | cut -d'>' -f2 | sort -V | tail -1)
   echo "Jetty runner $JETTY_VERSION"
   curl -L -o lib/jetty-runner.jar "$MAVEN/org/eclipse/jetty/jetty-runner/$JETTY_VERSION/jetty-runner-$JETTY_VERSION.jar"
   ```

5. Compile the client code to JavaScript:

   ```sh
   cd "$REPO/StockWatcher"
   CLASSPATH_GWT="src:../de.vogella.gwt.module.model/src:$GWT/gwt-user.jar:$GWT/gwt-dev.jar:$REPO/lib/guava-gwt.jar:$REPO/lib/guava.jar"
   java -cp "$CLASSPATH_GWT" com.google.gwt.dev.Compiler -war war com.google.gwt.sample.stockwatcher.StockWatcher
   ```

   The compiler shows warnings about `validation-api`. These warnings do not stop the compilation.

6. Compile the servlets, and copy `gwt-servlet.jar` to the `war` folder:

   ```sh
   mkdir -p war/WEB-INF/classes war/WEB-INF/lib
   javac -nowarn -cp "$CLASSPATH_GWT" -d war/WEB-INF/classes $(find src ../de.vogella.gwt.module.model/src -name '*.java')
   cp "$GWT/gwt-servlet.jar" war/WEB-INF/lib/
   ```

7. Start the web server:

   ```sh
   java --add-opens java.base/java.lang=ALL-UNNAMED -jar "$REPO/lib/jetty-runner.jar" --host 127.0.0.1 --port 8888 war
   ```

   GWT RPC needs the option `--add-opens` to send an exception, for example the "delisted" error. Without this option, the page shows "The call failed on the server" for the symbol `ERR`.

8. In a web browser, open <http://127.0.0.1:8888/StockWatcher.html>.

9. To stop the web server, press Ctrl+C in the terminal window.

To use a different update method, change `UPDATE_TYPE` in `StockWatcher.java`, and then do steps 5 to 7 again.

Known limitations:

- The update method is set when you compile. You cannot change it on the page.
- The GWT Super Dev Mode cannot compile Guava 17.0 with GWT 2.13.1. Use the full compilation in step 5.
- The GWT 2.13.1 development mode serves only static files, not servlets. Thus, the steps use the Jetty runner.
- Jetty shows the message "jetty-runner is deprecated". The runner still works.
- `FieldVerifier` is not used. It is part of the GWT project template.

## Credits

- StockWatcher comes from the [GWT tutorial](https://www.gwtproject.org/doc/latest/tutorial/index.html) by the GWT Project. The [GWT terms](https://www.gwtproject.org/terms.html) put the GWT sample code under the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0). The text of the tutorial, from which most of the comments come, is under the [Creative Commons Attribution 3.0 License](https://creativecommons.org/licenses/by/3.0/).
- The `de.vogella.gwt.module.model` module comes from a GWT tutorial by Lars Vogel ([vogella](https://www.vogella.com/)). The [vogella license](https://www.vogella.com/license.html) puts the example source code under the [Eclipse Public License 2.0](https://www.eclipse.org/legal/epl-2.0/).
