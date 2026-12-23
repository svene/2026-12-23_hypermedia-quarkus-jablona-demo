package dev.svenehrke.demo.inbound.web;

/** Every htmx/hyperscript event name used to coordinate the UI. */
public enum PersonEventName {
	PERSON_UPDATED,
	PersonDetailsRow_CloseCmd, // only used in templates
	PersonEditor_CloseRequested, // only used in templates
	;
}
