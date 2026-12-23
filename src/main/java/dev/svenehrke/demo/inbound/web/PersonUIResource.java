package dev.svenehrke.demo.inbound.web;

import dev.svenehrke.demo.core.PeopleService;
import io.github.svene.jablona.Html;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

/**
 * Component URLs — a separate concept from the REST-ish mutation endpoints in
 * {@link PersonActionResource}. Every GET route that renders an HTML fragment is
 * keyed by {@link PersonRouteName}; most are dispatched through the generic
 * "/uiroute/{name}" endpoint, while routes needing parameters beyond
 * {@code id} get their own dedicated {@code @Path} method (e.g. {@link #personTable}).
 */
@Path("/uiroute")
public class PersonUIResource {

	@Inject
	PeopleService peopleService;

	/**
	 * Handles every uiroute whose vm only ever depends on an (optional) {@code id}. A route
	 * needing different or additional parameters — like {@link #personTable} below — gets its
	 * own dedicated {@code @Path} method instead of growing this method's signature; JAX-RS
	 * matches the literal path first, so the two coexist without ambiguity.
	 */
	@GET
	@Path("/{name}")
	@Produces(MediaType.TEXT_HTML)
	public Html uiroute(@PathParam("name") String name, @QueryParam("id") Integer id) {
		PersonRouteName route;
		try {
			route = PersonRouteName.valueOf(name);
		} catch (IllegalArgumentException e) {
			throw new NotFoundException("Unknown uiroute: " + name);
		}
		return switch (route) {
			case Page -> PersonPage.render(new PersonPageModel(peopleService.personTableModel()));
			case PersonDetails -> PersonDetails.render(found(peopleService.personDetailModel(required(id))));
			case PersonDetailsCard -> PersonDetailsCard.render(found(peopleService.personDetailModel(required(id))));
			case PersonDetailsRow -> PersonDetailsRow.render(found(peopleService.personDetailModel(required(id))));
			case PersonRow -> PersonRow.render(found(peopleService.personTableRowModel(required(id))));
			case PersonEditor -> PersonEditor.render(found(peopleService.personEditModel(required(id))));
			default -> throw new IllegalStateException(route + " is served by its own dedicated endpoint, not " + getClass().getSimpleName() + "#uiroute");
		};
	}

	@GET
	@Path("/PersonTable")
	@Produces(MediaType.TEXT_HTML)
	public Html personTable(@QueryParam("search") String search) {
		return PersonTable.render(peopleService.peopleForSearch(search));
	}

	private static int required(Integer id) {
		if (id == null) throw new BadRequestException("id is missing");
		return id;
	}

	private static <T> T found(T model) {
		if (model == null) throw new NotFoundException("Unknown person");
		return model;
	}
}
