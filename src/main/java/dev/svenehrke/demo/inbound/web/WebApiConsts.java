package dev.svenehrke.demo.inbound.web;

/** The mutation endpoints served by {@link PersonActionResource}. */
public interface WebApiConsts {
	String PERSON = "/person/{id}";
	String DELETE = "/delete";

	static String personUrl(int id) {
		return PERSON.replace("{id}", String.valueOf(id));
	}
}
