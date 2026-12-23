package dev.svenehrke.demo.inbound.web.form;

import jakarta.ws.rs.FormParam;
import dev.svenehrke.demo.inbound.web.PersonEditModel;

public class PersonEditForm {

	@FormParam("id")
	public int id;

	@FormParam("firstName")
	public String firstName;

	@FormParam("lastName")
	public String lastName;

	@FormParam("streetName")
	public String streetName;

	public boolean isComplete() {
		return firstName != null && lastName != null && streetName != null;
	}

	public PersonEditModel toModel(int idFromPath) {
		return new PersonEditModel(idFromPath, firstName, lastName, streetName);
	}
}
