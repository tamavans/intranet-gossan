package es.gossan.intranet.config.db;

import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import javax.sql.DataSource;

import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;

import es.gossan.intranet.core.Context;

public class GossanProxyTransactionManager implements PlatformTransactionManager {

    private Map<String, DataSourceTransactionManager> cacheTransaction = null;

    public GossanProxyTransactionManager(Map<String, DataSource> datasources, DataSource securityDataSource) {
        cacheTransaction = new TreeMap<String, DataSourceTransactionManager>();

        cacheTransaction.put("securityDataSource", new DataSourceTransactionManager(securityDataSource));

        for (Entry<String, DataSource> entryDataource : datasources.entrySet()) {
            cacheTransaction.put(entryDataource.getKey(), new DataSourceTransactionManager(entryDataource.getValue()));
        }
    }

    private DataSourceTransactionManager getObject() {
        return cacheTransaction.get(Context.app.getProfile().getId());
    }

    @Override
    public TransactionStatus getTransaction(TransactionDefinition definition) throws TransactionException {
        return getObject().getTransaction(definition);
    }

    @Override
    public void commit(TransactionStatus status) throws TransactionException {
        getObject().commit(status);
    }

    @Override
    public void rollback(TransactionStatus status) throws TransactionException {
        getObject().rollback(status);
    }

}
