package dev.svenehrke.demo.inbound.web;

import dev.svenehrke.demo.core.PeopleService;
import io.github.svene.jhtml.Html;
import jakarta.inject.Inject;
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
	public String uiroute(@PathParam("name") String name, @QueryParam("id") Integer id) {
		PersonRouteName route;
		try {
			route = PersonRouteName.valueOf(name);
		} catch (IllegalArgumentException e) {
			throw new NotFoundException("Unknown uiroute: " + name);
		}
		Html html = switch (route) {
			case Page -> PersonPage.render(new PersonPageModel(peopleService.personTableModel()));
			case PersonDetails -> PersonDetails.render(peopleService.personDetailModel(id));
			case PersonDetailsCard -> PersonDetailsCard.render(peopleService.personDetailModel(id));
			case PersonDetailsRow -> PersonDetailsRow.render(peopleService.personDetailModel(id));
			case PersonRow -> PersonRow.render(peopleService.personTableRowModel(id));
			case PersonEditor -> PersonEditor.render(peopleService.personEditModel(id));
			default -> throw new IllegalStateException(route + " is served by its own dedicated endpoint, not " + getClass().getSimpleName() + "#uiroute");
		};
		return html.value();
	}

	@GET
	@Path("/PersonTable")
	@Produces(MediaType.TEXT_HTML)
	public String personTable(@QueryParam("search") String search) {
		return PersonTable.render(peopleService.peopleForSearch(search)).value();
	}
}
