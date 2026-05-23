package com.dutra.client.render;

import com.dutra.client.CraftmineClient;
import com.dutra.client.gl.Shader;
import com.dutra.client.gl.ShaderProgram;
import com.dutra.client.gl.Texture;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.nio.file.Path;

import static org.lwjgl.opengl.GL33.*;

public class GameRenderer {
	private static ShaderProgram positionColorProgram;
	private static ShaderProgram positionTextureProgram;

	private final CraftmineClient client;
	private final Camera camera;
	private final ChunkMeshBuilder chunkMeshBuilder;
	private final Texture textureAtlas;

	public GameRenderer(CraftmineClient client) {
		RenderSystem.initRendering();
		RenderSystem.enableDepthTesting();

		Shader posColorVertex = Shader.createFromResource(Shader.Type.VERTEX, Path.of("src/main/resources/shaders/posColor.vert"));
		Shader posColorFragment = Shader.createFromResource(Shader.Type.FRAGMENT, Path.of("src/main/resources/shaders/posColor.frag"));
		positionColorProgram = ShaderProgram.create(posColorVertex, posColorFragment);
		posColorVertex.release();
		posColorFragment.release();

		Shader posTexVertex = Shader.createFromResource(Shader.Type.VERTEX, Path.of("src/main/resources/shaders/posTex.vert"));
		Shader posTexFragment = Shader.createFromResource(Shader.Type.FRAGMENT, Path.of("src/main/resources/shaders/posTex.frag"));
		positionTextureProgram = ShaderProgram.create(posTexVertex, posTexFragment);
		posTexVertex.release();
		posTexFragment.release();

		this.client = client;
		camera = new Camera();
		textureAtlas = Texture.create("src/main/resources/textures/block/atlas.png");
		textureAtlas.bind();
		chunkMeshBuilder = new ChunkMeshBuilder();

		RenderSystem.clearColor(0.34f, 0.40f, 1.0f, 1.0f);
	}

	private Matrix4f getProjectionMatrix(float fov) {
		float aspect = (float) client.getWindow().getWidth() / client.getWindow().getHeight();
		return new Matrix4f().perspective((float) Math.toRadians(fov), aspect, 0.05f, 1000.0f);
	}

	public void render(float partialTicks) {
		RenderSystem.clear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

		camera.update(client.player, partialTicks);

		Vector3f front = new Vector3f(0, 0, 0);
		front.x = (float) (Math.cos(Math.toRadians(camera.getYaw())) * Math.cos(Math.toRadians(camera.getPitch())));
		front.y = (float) Math.sin(Math.toRadians(camera.getPitch()));
		front.z = (float) (Math.sin(Math.toRadians(camera.getYaw())) * Math.cos(Math.toRadians(camera.getPitch())));
		front.normalize();

		Vector3f target = new Vector3f();
		camera.getPosition().add(front, target);

		Matrix4f viewMatrix = new Matrix4f().lookAt(camera.getPosition(), target, Camera.WORLD_UP);
		Matrix4f projectionMatrix = getProjectionMatrix(client.getFov());

		RenderSystem.setActiveShader(positionTextureProgram);
		RenderSystem.uploadProjectionMatrix(projectionMatrix);
		RenderSystem.uploadViewMatrix(viewMatrix);

		client.getWorld().draw();
	}

	public void close() {
		textureAtlas.close();
		positionColorProgram.close();
		positionTextureProgram.close();
	}

	public ChunkMeshBuilder getChunkMeshBuilder() {
		return chunkMeshBuilder;
	}
}
