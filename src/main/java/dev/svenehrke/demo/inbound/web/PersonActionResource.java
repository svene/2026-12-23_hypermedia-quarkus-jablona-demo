package dev.svenehrke.demo.inbound.web;

import dev.svenehrke.demo.core.PeopleService;
import dev.svenehrke.demo.inbound.web.form.PersonEditForm;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * REST-ish mutation endpoints — a separate concept from the component URLs
 * dispatched through {@link PersonUIResource}.
 */
@Path("/")
public class PersonActionResource {

	@Inject
	PeopleService peopleService;

	@PUT
	@Path(WebApiConsts.PERSON)
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response updatePerson(@PathParam("id") int id, @BeanParam PersonEditForm personEditForm) {
		if (!personEditForm.isComplete()) throw new BadRequestException("A field is missing");
		if (peopleService.updatePerson(id, personEditForm.toModel(id)) == 0) throw new NotFoundException("Unknown person");
		return Response
			.ok()
			.header(
				HTMXConsts.HX_TRIGGER,
				"""
					{"%s": {"id": %d}}\
					""".formatted(PersonEventName.PERSON_UPDATED.name(), id)
			)
			.build();
	}

	@DELETE
	@Path(WebApiConsts.DELETE)
	public Response deleteRows(@QueryParam("selection") List<Integer> selection) {
		peopleService.deleteByIds(selection);
		return Response
			.ok()
			.header(HTMXConsts.HX_REDIRECT, "/uiroute/" + PersonRouteName.Page.name())
			.build();
	}

}
