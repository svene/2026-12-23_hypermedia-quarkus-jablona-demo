package dev.svenehrke.demo.inbound.web;

/** The component URLs served by {@link PersonUIResource}. */
public enum PersonRouteName {
	Page,
	PersonDetails,
	PersonDetailsCard,
	PersonDetailsRow,
	PersonTable,
	PersonRow,
	PersonEditor,
	;

	String url() {
		return "/uiroute/" + name();
	}

	String url(int id) {
		return url() + "?id=" + id;
	}
}
