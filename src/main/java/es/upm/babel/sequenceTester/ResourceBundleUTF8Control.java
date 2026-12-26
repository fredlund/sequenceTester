package es.upm.babel.sequenceTester;

import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class ResourceBundleUTF8Control extends ResourceBundle.Control {

     private static final String SUFFIX = "properties";
     private static final String ENCODE = "UTF-8";
     
     // override newBndle method like this
     @Override
     public ResourceBundle newBundle(String baseName, Locale locale, String format, ClassLoader loader, boolean reload)
         throws IllegalAccessException, InstantiationException, IOException {

         String bundleName = toBundleName(baseName, locale);
         String resourceName = toResourceName(bundleName, SUFFIX);

         InputStream is = loader.getResourceAsStream(resourceName);
         // Follow the ResourceBundle.Control contract: signal "not found"
         // with null so that the parent control can take over.
         if (is == null) return null;

         try (InputStream input = is;
             InputStreamReader isr = new InputStreamReader(input, ENCODE);
             BufferedReader reader = new BufferedReader(isr)) {
             return new PropertyResourceBundle(reader);
         }
     }
}
