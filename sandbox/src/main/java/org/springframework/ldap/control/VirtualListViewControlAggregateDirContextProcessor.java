/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.control;

import org.jspecify.annotations.NullUnmarked;

import org.springframework.ldap.core.support.AggregateDirContextProcessor;

/**
 * AggregateDirContextProcessor implementation for managing a virtual list view by
 * aggregating DirContextProcessor implementations for a VirtualListViewControl and its
 * required companion SortControl.
 *
 * @author Mattias Hellborg Arthursson
 * @author Ulrik Sandberg
 * @author Marius Scurtescu
 * @deprecated given that this draft was never finalized, please use
 * {@link ControlExchangeDirContextProcessor}, providing your own implementation of
 * {@link ControlExchange} with the control objects you choose to use
 */
@Deprecated
@NullUnmarked
public class VirtualListViewControlAggregateDirContextProcessor extends AggregateDirContextProcessor {

	private SortControlDirContextProcessor _sortControlDirContextProcessor;

	private VirtualListViewControlDirContextProcessor _virtualListViewControlDirContextProcessor;

	public VirtualListViewControlAggregateDirContextProcessor(String sortKey, int pageSize) {
		this(new SortControlDirContextProcessor(sortKey), new VirtualListViewControlDirContextProcessor(pageSize));
	}

	public VirtualListViewControlAggregateDirContextProcessor(String sortKey, int pageSize, int targetOffset,
			int listSize, VirtualListViewResultsCookie cookie) {
		this(new SortControlDirContextProcessor(sortKey),
				new VirtualListViewControlDirContextProcessor(pageSize, targetOffset, listSize, cookie));
	}

	public VirtualListViewControlAggregateDirContextProcessor(
			SortControlDirContextProcessor sortControlDirContextProcessor,
			VirtualListViewControlDirContextProcessor virtualListViewControlDirContextProcessor) {
		this._sortControlDirContextProcessor = sortControlDirContextProcessor;
		this._virtualListViewControlDirContextProcessor = virtualListViewControlDirContextProcessor;

		addDirContextProcessor(sortControlDirContextProcessor);
		addDirContextProcessor(virtualListViewControlDirContextProcessor);
	}

	public VirtualListViewResultsCookie getCookie() {
		return this._virtualListViewControlDirContextProcessor.getCookie();
	}

}
