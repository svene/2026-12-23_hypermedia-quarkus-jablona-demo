let applicationId;
const source = new EventSource("/dev-reload");
source.addEventListener("application", event => {
	if (applicationId && applicationId !== event.data) {
		console.log("Reload triggered");
		location.reload();
	}
	applicationId = event.data;
});
// Closed for good means an error page instead of events: the change does not compile. Reload to show why.
source.addEventListener("error", () => {
	if (applicationId && source.readyState === EventSource.CLOSED) location.reload();
});
