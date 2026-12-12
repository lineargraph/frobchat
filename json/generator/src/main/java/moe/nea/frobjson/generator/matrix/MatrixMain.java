package moe.nea.frobjson.generator.matrix;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Arrays;

public class MatrixMain {
	public static Logger log = LoggerFactory.getLogger(MatrixMain.class);

	public static void main(String[] args) {
		if (args.length != 0) {
			System.err.println("Incorrect arguments: " + Arrays.asList(args));
			System.exit(1);
		}
		var matrixSpecRoot = Path.of(System.getProperty("matrixApi.matrixSpecRoot", "matrix-spec"));
		var extraSchemasRoot = Path.of(System.getProperty("matrixApi.extraSchemaRoot", "json/matrix/src/main/schemas"));
		var destinationFolder = Path.of(System.getProperty("matrixApi.destinationFolder", "test-output"));
		log.info("Configuration:");
		log.info("matrixApi.matrixSpecRoot: {}", matrixSpecRoot);
		log.info("matrixApi.extraSchemaRoot: {}", extraSchemasRoot);
		log.info("matrixApi.destinationFolder: {}", destinationFolder);
		var matrixGenerator = new MatrixGenerator(matrixSpecRoot, destinationFolder, extraSchemasRoot);
		var clientServerApi = matrixGenerator.apiGenerator("client-server");
		var schemaLibrary = matrixGenerator.schemaLibrary();
		schemaLibrary.override(ctx -> ctx.ifPath("api/client-server/login.yaml")
			.ifJson(node ->
				node.has("properties")
					&& node.get("properties").has("medium"))
			.thenUseExtraSchema("api/client-server/login.yaml"));
		schemaLibrary.override(ctx -> ctx.ifPath("api/client-server/definitions/user_identifier.yaml")
			.ifTitle("User identifier")
			.thenUseClass("moe.nea.frobmatrix.api.clientserver.definitions.useridentifier.UserIdentifier"));
		schemaLibrary.override(ctx ->
			ctx.ifPath("api/client-server/room_summary.yaml")
				.ifJson(it -> {
					var node = it.at("/allOf/0/$ref");
					return node.asString("").equals("../client-server/definitions/room_summary.yaml");
				})
				.thenUseExtraSchema("api/client-server/room_summary_response.yaml"));
		schemaLibrary.override(ctx ->
			ctx.ifPath("api/client-server/room_summary.yaml")
				.ifJson(it -> it.has("$ref") && it.get("$ref").asString().startsWith("../client-server/"))
				.thenUse(() -> new MemberType.FileReference(
					ctx.library(),
					ctx.context.context().file(),
					ctx.json().get("$ref").asString().substring("../client-server/".length())
				)));
		schemaLibrary
			.override(ctx ->
				ctx.ifPath("api/client-server/definitions/client_event_without_room_id.yaml")
					.ifTitle("ClientEventWithoutRoomID")
					.ifJson(it -> !it.has("properties"))
					.thenUseClass("moe.nea.frobmatrix.api.clientserver.definitions.clienteventwithoutroomid.ClientEventWithoutRoomId"));
		schemaLibrary
			.override(ctx ->
				ctx.ifPath("api/client-server/definitions/client_event_without_room_id.yaml")
					.ifTitle("EventContent")
					.thenUseClass("moe.nea.frobmatrix.event.RawEventContent"));
		schemaLibrary
			.override(ctx ->
				ctx.ifPath("api/client-server/definitions/client_event_without_room_id.yaml")
					.ifJson(it -> it.has("description") && it.get("description").asString().contains("The body of this event"))
					.thenUseClass("moe.nea.frobmatrix.event.RawEventContent"));
		schemaLibrary
			.override(ctx ->
				ctx.ifPath(path -> path.endsWith("/core-event-schema/event.yaml"))
					.thenUseClass("moe.nea.frobmatrix.eventschemas.schema.coreeventschema.event.Event"));
		schemaLibrary
			.override(ctx ->
				ctx.ifPath("api/client-server/definitions/request_email_validation.yaml")
					.thenUseClass("java.lang.Void"));
		schemaLibrary
			.override(ctx ->
				ctx.ifPath("api/client-server/definitions/request_msisdn_validation.yaml")
					.thenUseClass("java.lang.Void"));
//		schemaLibrary
//			.override(ctx ->
//				ctx.ifPath(path -> path.endsWith("/core-event-schema/stripped_state.yaml"))
//					.thenUseClass("moe.nea.frobmatrix.event.StrippedStateEvent"));

		clientServerApi.generateRoutes("room_summary.yaml");
		clientServerApi.generateRoutes("wellknown.yaml");
		clientServerApi.generateRoutes("whoami.yaml");
		clientServerApi.generateRoutes("admin.yaml");
		clientServerApi.generateRoutes("registration_tokens.yaml");
		clientServerApi.generateRoutes("login.yaml");
		clientServerApi.generateRoutes("keys.yaml");
		clientServerApi.generateRoutes("sync.yaml");
		clientServerApi.generateRoutes("account-data.yaml");
		clientServerApi.generateRoutes("profile.yaml");
		clientServerApi.generateRoutes("password_management.yaml");
		clientServerApi.generateRoutes("room_send.yaml");

		schemaLibrary.loadDefinitions("api/client-server/definitions/m.mentions.yaml");

		var eventGenerator = new EventGenerator(matrixGenerator);
		eventGenerator.generateEventType("m.dummy.yaml");
		eventGenerator.generateEventType("m.direct.yaml");
		eventGenerator.generateEventType("m.fully_read.yaml");
		eventGenerator.generateEventType("m.ignored_user_list.yaml");
		eventGenerator.generateEventType("m.room.name.yaml");
		eventGenerator.generateEventType("m.room.pinned_events.yaml");
		eventGenerator.generateEventType(new SchemaLibrary.SchemaReferencePath(Path.of("m.room.member.yaml"), SchemaLibrary.DataRoot.EXTRA));
		eventGenerator.messageType = eventGenerator.generateEventType(new SchemaLibrary.SchemaReferencePath(Path.of("m.room.message.yaml"), SchemaLibrary.DataRoot.EXTRA));
		eventGenerator.generateMessageType("m.room.message$m.text.yaml");
		eventGenerator.generateMessageType("m.room.message$m.emote.yaml");
		eventGenerator.generateMessageType("m.room.message$m.image.yaml");

		matrixGenerator.writeAll();
	}
}
