package dev.svenehrke.demo.inbound.web.infra;

import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.vertx.web.Route;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.UUID;

/**
 * Lets the browser reload by itself after a change, see dev.js. Quarkus only looks for changes when a request comes in,
 * so this answers at once instead of keeping the stream open: the browser then asks again every second. After a
 * change it gets the id of the restarted application.
 */
@IfBuildProfile("dev")
@ApplicationScoped
public class DevReloadSSE {

	private final String applicationId = UUID.randomUUID().toString();

	@Route(path = "/dev-reload", methods = Route.HttpMethod.GET)
	void stream(RoutingContext ctx) {
		ctx.response()
			.putHeader("Content-Type", "text/event-stream")
			.putHeader("Cache-Control", "no-cache")
			.end("retry: 1000\nevent: application\ndata: " + applicationId + "\n\n");
	}
}
