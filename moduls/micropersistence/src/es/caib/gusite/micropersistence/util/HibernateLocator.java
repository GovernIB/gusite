package es.caib.gusite.micropersistence.util;

import java.net.URL;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Interceptor;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AnnotationConfiguration;
import org.hibernate.cfg.Environment;


/**
 * Clase HibernateLocator
 * 
 * @author INDRA
 */
public class HibernateLocator {

	protected static Log log = LogFactory.getLog(HibernateLocator.class);

	private static SessionFactory sf;
	private static final HibernateLocator INSTANCE = new HibernateLocator();

	private HibernateLocator() {
	}

	public static HibernateLocator getInstance() {
		return INSTANCE;
	}

	/** Una factoria por classloader; no se recrea por identidad del proxy JNDI. */
	public static synchronized SessionFactory getSessionFactory() {
		if (sf == null || sf.isClosed()) {
			sf = initSessionFactory();
			log.info("SessionFactory Hibernate inicializada");
		}
		return sf;
	}

	/**
	 * Solo para mantenimiento, con trafico y trabajos detenidos y transacciones
	 * finalizadas. No invocar desde peticiones: el bloqueo protege la factoria,
	 * no las sesiones que ya han sido entregadas a los llamantes.
	 * Para cambiar el datasource en produccion se recomienda reiniciar JBoss.
	 */
	@Deprecated
	public static synchronized void resetSessionFactory() {
		log.warn("Reinicializando SessionFactory Hibernate (solo mantenimiento)");
		if (sf != null && !sf.isClosed()) {
			sf.close();
		}
		sf = null;
		getSessionFactory();
	}

	public static SessionFactory initSessionFactory() {
		try {
			System.setProperty(Environment.USE_STREAMS_FOR_BINARY, "true");
		} catch (SecurityException e) {
			log.warn("No s'ha pogut fixar la propietat "
					+ Environment.USE_STREAMS_FOR_BINARY);
		}
		try {
			ClassLoader cl = Thread.currentThread().getContextClassLoader();
			URL url = cl.getResource("hibernate-microsites.cfg.xml");
			Interceptor interceptor = new ChainedInterceptor(
					new Interceptor[] { });// new IndexerInterceptor() });

			// Configuration cfg = new
			// Configuration().configure(url).setInterceptor(interceptor);
			AnnotationConfiguration cfg = new AnnotationConfiguration();
			cfg.configure(url).setInterceptor(interceptor);

			return cfg.buildSessionFactory();
		} catch (HibernateException e) {
			log.error("error de hibernate " + e.getMessage());
			throw new RuntimeException(e);
		}
	}

}
