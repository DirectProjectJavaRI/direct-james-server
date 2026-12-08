package org.nhindirect.james.server.modules;

import org.apache.james.CoreDataModule;
import org.apache.james.modules.data.JPAMailRepositoryModule;
import org.apache.james.modules.data.JPARecipientRewriteTableModule;

import com.google.inject.AbstractModule;

/**
 * Equivalent of James' JPADataModule, except that the domain list comes from the config service.
 * The users repository module is chosen separately.
 * @author Greg Meyer
 * @since 6.0.1
 */
public class HybridDataModule extends AbstractModule
{
    @Override
    protected void configure() 
    {
        install(new CoreDataModule());
        install(new ConfigServiceDomainListModule());
        install(new JPARecipientRewriteTableModule());
        install(new JPAMailRepositoryModule());
    }
}
