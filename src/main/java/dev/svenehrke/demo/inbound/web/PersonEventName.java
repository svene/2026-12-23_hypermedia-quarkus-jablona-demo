package dev.svenehrke.demo.inbound.web;

import io.github.svene.jhtml.Html;

/** Every htmx/hyperscript event name used to coordinate the UI. */
public enum PersonEventName {
	PERSON_UPDATED,
	PersonDetailsRow_CloseCmd, // only used in templates
	PersonEditor_CloseRequested, // only used in templates
	;

	/**
	 * The name as code, for a hyperscript attribute: jhtml refuses plain text there.
	 * Raw is safe because a name is a Java identifier.
	 */
	Html hyperscript() {
		return Html.raw(name());
	}
}
