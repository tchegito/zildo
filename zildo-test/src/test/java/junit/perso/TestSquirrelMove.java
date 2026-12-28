package junit.perso;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import tools.EngineUT;
import zildo.monde.sprites.SpriteEntity;
import zildo.monde.sprites.desc.ElementDescription;
import zildo.monde.sprites.persos.ControllablePerso;
import zildo.monde.sprites.persos.PersoPlayer;
import zildo.monde.sprites.utils.MouvementZildo;
import zildo.monde.util.Angle;
import zildo.monde.util.Point;
import zildo.monde.util.Vector2f;
import zildo.resource.Constantes;
import zildo.resource.KeysConfiguration;
import zildo.server.EngineZildo;

public class TestSquirrelMove extends EngineUT {

	PersoPlayer squirrel;
	
	private void init(String mapName, int x, int y) {
		mapUtils.loadMap(mapName);
		squirrel = spawnZildo(x, y);
		Assert.assertEquals(Constantes.ZILDO_SPEED, squirrel.getSpeed(), 0f);
		squirrel.setAppearance(ControllablePerso.PRINCESS_BUNNY);
		Assert.assertEquals(Constantes.ROXY_SPEED, squirrel.getSpeed(), 0f);
		waitEndOfScripting();
	}
	
	// Squirrel should be able to jump on a stump from grass
	@Test
	public void jumpOnStump() {
		init("sousbois6", 336, 436);
		
		// Walk to the stump
		simulateDirection(new Vector2f(0, 1f));
		renderFrames(20);
		
		// Check that squirrel doesn't walk on stump without jumping
		Assert.assertEquals(0, (int) squirrel.z);
		
		squirrel.jump();
		renderFrames(20);
		Assert.assertEquals(5, (int) squirrel.z);
	}
	
	// Squirrel shouldn't from mud (because its jumps is lower)
	@Test
	public void jumpOnStumpUnderMud() {
		init("sousbois6", 207, 401);
		
		// Walk to the stump
		simulateDirection(new Vector2f(0, 1f));
		renderFrames(10);
		
		// Check that squirrel doesn't walk on stump without jumping
		Assert.assertEquals(0, (int) squirrel.z);
		
		squirrel.jump();
		renderFrames(20);
		Assert.assertEquals(0, (int) squirrel.z);
	}
	
	@Test
	public void jumpFromStumpUnderMud() {
		init("sousbois6", 207, 428);
		squirrel.z = 5;
		
		squirrel.jump();
		int maxZ = 0;
		for (int i=0;i<100;i++) {
			renderFrames(1);
			maxZ = Math.max((int) squirrel.z, maxZ);
		}
		Assert.assertTrue("Squirrel should have reach z=10, but measured max was "+maxZ, maxZ > 10);
		
	}
	@Test
	public void fallFromStumpOnPlot() {
		// Place squirrel on a high stump, just on the right of a plot
		init("sousbois3", 222, 506);
		squirrel.z = 8;
		
		// Walks to fall on the plot
		simulateDirection(new Vector2f(-1, 0));
		
		renderFrames(30);
		Assert.assertEquals(MouvementZildo.TOMBE, squirrel.getMouvement());
		simulateDirection(null);
		renderFrames(30);
		Assert.assertEquals(MouvementZildo.VIDE, squirrel.getMouvement());

		Assert.assertEquals(0, (int) squirrel.z);
	}
	
	/** Check that squirrel can jump on get back on the same floor (B17 from Ruben's list) **/
	@Test
	public void jumpOnBridge() {
		init("sousbois7", 751, 266);
		squirrel.floor = 1;
		
		squirrel.jump();
		renderFrames(1);
		while (squirrel.z > 0) {
			renderFrames(1);
		}
		Assert.assertEquals(1,  squirrel.floor);
	}

	/** Player could be "jumped" because of a ledge, and would still be able to jump on its own. No way ! Ruben's list B26 **/
	@Test
	public void doubleJump() {
		init("sousbois7", 682, 110);
		simulateDirection(0, 1);
		renderFrames(50);
		// Make sure squirrel is jumping
		Assert.assertEquals(MouvementZildo.SAUTE, squirrel.getMouvement());
		simulateDirection(0, 0);
		simulateKeyPressed(KeysConfiguration.PLAYERKEY_ATTACK.code);
		renderFrames(5);
		Assert.assertEquals(MouvementZildo.SAUTE, squirrel.getMouvement());
	}
	
	@Test
	public void fallAndRemoveShadow() {
		init("natureb9", 515, 78);
		EngineZildo.backUpGame();
		EngineZildo.mapManagement.setStartLocation("natureb9", new Point(515, 78), Angle.NORD, 1);
		simulateDirection(1, 0);
		// Wait for hero to fall in abyss
		while (squirrel.zoom == 255) {
			renderFrames(1);
		}
		while (squirrel.x != 515) {
			renderFrames(1);
		}
		// Hero has respawn, so look for the forgotten shadow
		SpriteEntity entity = EngineZildo.spriteManagement.getSpriteEntities(null).stream()
				.filter(e -> e.getDesc()== ElementDescription.SHADOW && e.x > 500)
				.findFirst().orElse(null);
		
		Assert.assertNull("We shouldn't have this shadow here ! ", entity);
	}
	
	@Test
	public void jumpOnPedestal() {
		init("natureb8", 168-20, 127);
		simulateDirection(-1, 0);
		renderFrames(10);
		squirrel.jump();
		for (int i=0;i<15;i++) {
			renderFrames(1);
		}
		simulateDirection(0, 0);
		for (int i=0;i<10;i++) {
			renderFrames(1);
		}
		Assert.assertEquals(5, squirrel.z, 0);
		Assert.assertEquals(127,  (int) squirrel.y);
		// Jump again
		squirrel.jump();
		while (squirrel.getMouvement() == MouvementZildo.TOMBE) {
			renderFrames(1);
		}
		Assert.assertEquals(5, squirrel.z, 0);
	}
	
	@Test
	public void jumpOnRopeBorder() {
		init("natureb9", 504, 106);
		simulateDirection(-1, 0);
		while (squirrel.x >= 471.28674-2) {//,110.74693
			renderFrames(1);
		}
		squirrel.jump();
		for (int i=0;i<25+100;i++) {
			renderFrames(1);
			if (squirrel.z == 5.0) { // Cancel movement as soon as squirrel is on the rope
				simulateDirection(null);
			}
		}
		// Squirrel shoud have been projected at the opposite of the rope
		Assert.assertEquals(0,  (int) squirrel.z);
		Assert.assertEquals(MouvementZildo.VIDE, squirrel.getMouvement());
		List<SpriteEntity> ropes = findEntitiesByDesc(ElementDescription.ROPE);
		
		for (SpriteEntity rope: ropes) {
			Assert.assertTrue("Squirrel shouldn't be colliding with the rope !", Point.distance(rope.x, squirrel.y, squirrel.x, squirrel.y) > 3);
		}
	}
	
	@Test
	public void jumpInVoid() {
		init("natureb7", 233, 87);
		simulateDirection(-1, 0);
		renderFrames(10);
		squirrel.jump();
		renderFrames(20);
		Assert.assertEquals(MouvementZildo.TOMBE, squirrel.getMouvement());
		renderFrames(20);
		Assert.assertEquals(true, EngineZildo.scriptManagement.isScripting());
	}
	
	@Test
	public void jumpInVoidUnderEdge() {
		init("natureb7", 233, 87);
		simulateDirection(-1, 0);
		while (squirrel.x > 219) {
			renderFrames(1);
		}
		squirrel.jump();
		Assert.assertEquals(1, squirrel.floor);
		while(squirrel.x > 183) {
			renderFrames(1);
		}
		Assert.assertEquals(-1,  (int) squirrel.z);
		Assert.assertEquals(0, squirrel.floor);
	}
}
