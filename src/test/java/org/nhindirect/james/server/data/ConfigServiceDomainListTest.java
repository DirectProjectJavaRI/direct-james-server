package org.nhindirect.james.server.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;

import org.apache.james.core.Domain;
import org.apache.james.dnsservice.api.DNSService;
import org.apache.james.domainlist.api.DomainListException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nhind.config.rest.DomainService;

public class ConfigServiceDomainListTest
{
	private DomainService domService;

	private ConfigServiceDomainList domainList;

	@BeforeEach
	public void setUp() throws Exception
	{
		domService = mock(DomainService.class);
		domainList = new ConfigServiceDomainList(mock(DNSService.class), domService);
		domainList.initialize();
	}

	private static org.nhindirect.config.model.Domain configDomain(String name)
	{
		final org.nhindirect.config.model.Domain domain = new org.nhindirect.config.model.Domain();
		domain.setDomainName(name);
		return domain;
	}

	@Test
	public void testConfigure_assertNoDomainsWritten() throws Exception
	{
		verify(domService, never()).addDomain(any());
	}

	@Test
	public void testGetDomains_assertReflectsConfigServiceOnEveryCall() throws Exception
	{
		when(domService.searchDomains("", null))
			.thenReturn(Arrays.asList(configDomain("one.com")))
			.thenReturn(Arrays.asList(configDomain("one.com"), configDomain("two.com")));

		assertEquals(Arrays.asList(Domain.of("one.com")), domainList.getDomains());
		assertEquals(Arrays.asList(Domain.of("one.com"), Domain.of("two.com")), domainList.getDomains());
	}

	@Test
	public void testContainsDomain_partialName_assertNotContained() throws Exception
	{
		// the config service search matches partial names
		when(domService.searchDomains("trust.org", null)).thenReturn(Arrays.asList(configDomain("direct.directtrust.org")));
		when(domService.getDomain("direct.directtrust.org")).thenReturn(configDomain("direct.directtrust.org"));

		assertFalse(domainList.containsDomain(Domain.of("trust.org")));
		assertTrue(domainList.containsDomain(Domain.of("direct.directtrust.org")));
	}

	@Test
	public void testRemoveDomain_existingDomain_assertDeleted() throws Exception
	{
		when(domService.getDomain("one.com")).thenReturn(configDomain("one.com"));
		when(domService.searchDomains("", null)).thenReturn(Arrays.asList(configDomain("one.com")));

		domainList.removeDomain(Domain.of("one.com"));

		verify(domService).deleteDomain("one.com");
	}

	@Test
	public void testRemoveDomain_unknownDomain_assertException() throws Exception
	{
		when(domService.searchDomains("", null)).thenReturn(Collections.emptyList());

		assertThrows(DomainListException.class, () -> domainList.removeDomain(Domain.of("unknown.com")));

		verify(domService, never()).deleteDomain(any());
	}

	@Test
	public void testGetDefaultDomain() throws Exception
	{
		when(domService.searchDomains("", null))
			.thenReturn(Collections.emptyList())
			.thenReturn(Arrays.asList(configDomain("one.com")));

		assertEquals(Domain.LOCALHOST, domainList.getDefaultDomain());
		assertEquals(Domain.of("one.com"), domainList.getDefaultDomain());
	}
}
