/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.hextech.CaseRarity;
import com.shatteredpixel.shatteredpixeldungeon.items.hextech.HextechCasePool;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CaseSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

//A CS:GO style case-opening window. The strip of items accelerates, coasts, then decelerates
//and stops with the "winning" item centered under the marker, which is then given to the hero.
public class WndCaseOpening extends Window {

	//test-only: multiplies the animation clock, so automated tests don't need to wait in real time
	public static float timeScale = 1f;

	//test-only listener, fired whenever a prize is handed over
	public interface RewardListener {
		void onReward( Item item, CaseRarity rarity, boolean delivered );
	}
	public RewardListener rewardListener = null;

	private static final int MARGIN		= 6;
	private static final int GAP		= 6;
	private static final int TITLE_H	= 30;
	private static final int VIEW_H		= CaseSlot.SIZE + 16;
	private static final int INFO_H		= 14;
	private static final int BTN_H		= 18;
	private static final int STRIDE		= CaseSlot.SIZE + 8;

	private static final int PANEL_COLOR	= 0xFF070C12;
	private static final int ACCENT_COLOR	= 0xFF25E6FF;
	private static final int ACCENT_DIM	= 0x5525E6FF;
	private static final int HINT_COLOR		= 0xFF7FB6C6;

	//spin tuning, in UI pixels / seconds
	private static final float MAX_SPEED	= 550f;
	private static final float ACCELERATION	= 1600f;
	private static final float MIN_DECEL	= 220f; //slowest allowed stop, keeps the deceleration from dragging on

	private static final int TARGET_MIN	= 38; //in strip slots
	private static final int TARGET_MAX	= 50;

	private final HextechCasePool pool;

	private final int viewW;

	private Camera stripCam;
	private Group strip;
	private final ArrayList<CaseSlot> slots = new ArrayList<>();
	private ColorBlock marker;
	private StyledButton btnStart;
	private RenderedTextBlock result;

	//items shown by the strip, generated lazily as the strip is scrolled through
	private final ArrayList<HextechCasePool.Drop> stripItems = new ArrayList<>();

	private enum State {
		IDLE, ACCEL, COAST, DECEL, DONE
	}
	private State state = State.IDLE;

	private float offset = 0;		//strip scroll position, in pixels
	private float speed = 0;		//current scroll speed, in pixels/second
	private float coastLeft = 0;
	private float decelStartOffset = 0;
	private float decelStartSpeed = 0;
	private float decelTime = 0;
	private float decel = 0;

	private int targetIndex = -1;
	private float targetOffset = 0;
	private HextechCasePool.Drop winner = null;
	private float rewardDelay = 0;

	public WndCaseOpening( HextechCasePool pool ) {
		super();

		this.pool = pool;

		int screenW = PixelScene.uiCamera.width;
		viewW = Math.max( 160, Math.min( screenW - 24, 10 * STRIDE ) );
		int w = viewW + 2*MARGIN;
		int h = TITLE_H + VIEW_H + GAP + INFO_H + GAP + BTN_H + MARGIN;

		resize( w, h );
		buildUI();
	}

	private void buildUI() {

		//dark panel, so the coloured slots stand out against the window chrome
		ColorBlock panel = new ColorBlock( width - 8, height - 8, PANEL_COLOR );
		panel.x = 4;
		panel.y = 4;
		add( panel );

		//thin neon border around the panel
		ColorBlock borderTop = new ColorBlock( width - 8, 1, ACCENT_DIM );
		borderTop.x = 4;
		borderTop.y = 4;
		add( borderTop );

		ColorBlock borderBottom = new ColorBlock( width - 8, 1, ACCENT_DIM );
		borderBottom.x = 4;
		borderBottom.y = height - 5;
		add( borderBottom );

		ColorBlock borderLeft = new ColorBlock( 1, height - 10, ACCENT_DIM );
		borderLeft.x = 4;
		borderLeft.y = 5;
		add( borderLeft );

		ColorBlock borderRight = new ColorBlock( 1, height - 10, ACCENT_DIM );
		borderRight.x = width - 5;
		borderRight.y = 5;
		add( borderRight );

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( this, "title" ), 10 );
		title.hardlight( ACCENT_COLOR );
		title.setPos( (width - title.width())/2f, 2 );
		PixelScene.align( title );
		add( title );

		RenderedTextBlock subtitle = PixelScene.renderTextBlock( Messages.get( this, "subtitle" ), 6 );
		subtitle.hardlight( HINT_COLOR );
		subtitle.setPos( (width - subtitle.width())/2f, title.bottom() + 3 );
		PixelScene.align( subtitle );
		add( subtitle );

		ColorBlock accent = new ColorBlock( width - 24, 2, ACCENT_COLOR );
		accent.x = 12;
		accent.y = TITLE_H - 6;
		add( accent );

		//thin gold line marking the centre of the case; drawn behind the slots,
		//so it only shows in the margins above and below the item row
		marker = new ColorBlock( 2, VIEW_H, ACCENT_COLOR );
		marker.x = MARGIN + viewW/2f - 1;
		marker.y = TITLE_H;
		add( marker );

		//the strip is drawn through its own camera, which also clips it to the viewport
		stripCam = new Camera( 0, 0, viewW, VIEW_H, PixelScene.defaultZoom );
		Camera.add( stripCam );

		strip = new Group();
		strip.camera = stripCam;
		add( strip );

		int slotCount = (int)Math.ceil( viewW / (float)STRIDE ) + 2;
		for (int i = 0; i < slotCount; i++) {
			CaseSlot slot = new CaseSlot();
			slot.index = i;
			HextechCasePool.Drop drop = itemAt( i );
			slot.item( drop.item, drop.rarity );
			strip.add( slot );
			slots.add( slot );
		}

		result = PixelScene.renderTextBlock( "", 7 );
		add( result );
		showHint();

		btnStart = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get( this, "start" ), 8 ) {
			@Override
			protected void onClick() {
				startSpin();
			}
		};
		btnStart.textColor( ACCENT_COLOR );
		int btnW = Math.min( viewW, 168 );
		btnStart.setRect( MARGIN + (viewW - btnW)/2f, TITLE_H + VIEW_H + GAP + INFO_H + GAP, btnW, BTN_H );
		add( btnStart );
	}

	private void showHint() {
		result.text( Messages.get( this, "hint" ) );
		result.resetColor();
		result.hardlight( HINT_COLOR );
		result.setPos( (width - result.width())/2f, TITLE_H + VIEW_H + GAP + (INFO_H - result.height())/2f );
		result.visible = true;
	}

	@Override
	public void update() {
		super.update();

		float dt = Math.min( Game.elapsed, 0.05f ) * timeScale;
		if (state == State.ACCEL || state == State.COAST || state == State.DECEL) {
			step( dt );
		}

		if (state == State.DONE && rewardDelay > 0) {
			rewardDelay -= Game.elapsed * timeScale;
			if (rewardDelay <= 0) {
				giveReward();
			}
		}

		layoutStrip();
		layoutStripCamera();
	}

	private void layoutStripCamera() {
		Point p = camera().cameraToScreen( MARGIN, TITLE_H );
		stripCam.x = p.x;
		stripCam.y = p.y;
		stripCam.resize( viewW, VIEW_H );
	}

	private void layoutStrip() {
		int count = slots.size();
		float y = (VIEW_H - CaseSlot.SIZE)/2f;

		for (int i = 0; i < count; i++) {
			CaseSlot slot = slots.get( i );
			float sx = slot.index * STRIDE - offset;

			//recycle slots that have scrolled off of the left edge
			while (sx < -STRIDE) {
				slot.index += count;
				sx += count * STRIDE;
				HextechCasePool.Drop drop = itemAt( slot.index );
				slot.item( drop.item, drop.rarity );
			}

			slot.setPos( sx, y );
		}
	}

	private HextechCasePool.Drop itemAt( int index ) {
		while (stripItems.size() <= index) {
			if (index == targetIndex && winner != null) {
				stripItems.add( winner );
			} else {
				stripItems.add( pool.roll() );
			}
		}
		return stripItems.get( index );
	}

	public void startSpin() {
		if (state == State.ACCEL || state == State.COAST || state == State.DECEL) {
			return;
		}

		btnStart.enable( false );
		result.visible = false;

		stripItems.clear();
		targetIndex = Random.Int( TARGET_MIN, TARGET_MAX );
		winner = pool.roll();
		targetOffset = targetIndex * STRIDE + CaseSlot.SIZE/2f - viewW/2f;

		for (int i = 0; i < slots.size(); i++) {
			CaseSlot slot = slots.get( i );
			slot.highlight( false );
			slot.index = i;
			HextechCasePool.Drop drop = itemAt( i );
			slot.item( drop.item, drop.rarity );
			slot.setPos( i * STRIDE, (VIEW_H - CaseSlot.SIZE)/2f );
		}

		offset = 0;
		speed = 0;
		coastLeft = 0;
		decel = 0;
		decelTime = 0;
		rewardDelay = 0;
		state = State.ACCEL;
	}

	private void step( float dt ) {
		switch (state) {

			case ACCEL:
				speed = Math.min( MAX_SPEED, speed + ACCELERATION * dt );
				offset += speed * dt;
				if (speed >= MAX_SPEED) {
					state = State.COAST;
					coastLeft = Random.Float( 0.4f, 0.8f );
				}
				break;

			case COAST: {
				offset += speed * dt;
				coastLeft -= dt;

				//the random coast time can end while there is still too much strip left,
				//in which case we keep coasting until the stop can be smooth
				float remaining = targetOffset - offset;
				if (coastLeft <= 0 && remaining <= speed * speed / (2f * MIN_DECEL)) {
					startDecel();
				}
				break;
			}

			case DECEL: {
				decelTime += dt;
				offset = decelStartOffset + decelStartSpeed * decelTime - decel * decelTime * decelTime / 2f;
				speed = decelStartSpeed - decel * decelTime;
				if (speed <= 0) {
					offset = targetOffset;
					speed = 0;
					finishSpin();
				}
				break;
			}
		}
	}

	//starts decelerating at a rate which stops the strip exactly on the target slot
	private void startDecel() {
		float remaining = targetOffset - offset;
		if (remaining < 1f) {
			offset = targetOffset;
			finishSpin();
			return;
		}

		decelStartOffset = offset;
		decelStartSpeed = speed;
		decelTime = 0;
		decel = speed * speed / (2f * remaining);
		state = State.DECEL;
	}

	private void finishSpin() {
		state = State.DONE;
		offset = targetOffset;
		speed = 0;

		layoutStrip();
		for (CaseSlot slot : slots) {
			if (slot.index == targetIndex) {
				slot.highlight( true );
				break;
			}
		}

		if (winner != null) {
			result.text( Messages.get( this, "result",
					Messages.titleCase( winner.item.name() ), winner.rarity.title() ) );
			result.hardlight( winner.rarity.color );
			result.setPos( (width - result.width())/2f, TITLE_H + VIEW_H + GAP + (INFO_H - result.height())/2f );
			result.visible = true;
		}

		rewardDelay = 0.9f;
		Sample.INSTANCE.play( Assets.Sounds.ITEM );
	}

	//hands the winning item to the hero, or drops it at their feet if their bag is full
	private void giveReward() {
		if (winner == null) {
			return;
		}

		Item reward = winner.item;
		CaseRarity rarity = winner.rarity;
		winner = null;

		boolean delivered = false;
		if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
			delivered = reward.collect();
			if (!delivered && Dungeon.level != null) {
				Dungeon.level.drop( reward, Dungeon.hero.pos ).sprite.drop();
				delivered = true;
			}
		}

		if (rewardListener != null) {
			rewardListener.onReward( reward, rarity, delivered );
		}

		btnStart.enable( true );
	}

	public boolean isSpinning() {
		return state == State.ACCEL || state == State.COAST || state == State.DECEL;
	}

	//jumps straight to the end of the spin, without running the rest of the animation
	private void finishImmediately() {
		if (isSpinning()) {
			state = State.DONE;
			offset = targetOffset;
			speed = 0;
			rewardDelay = 0;
		}
	}

	//test-only: ends the current spin and hands the prize over right away
	public void finishNow() {
		finishImmediately();
		if (winner != null) {
			giveReward();
		}
	}

	@Override
	public void onBackPressed() {
		finishImmediately();
		super.onBackPressed();
	}

	@Override
	public void destroy() {
		//closing the window must never eat a drop: hand the item over before the window goes away
		finishImmediately();
		if (winner != null) {
			giveReward();
		}

		super.destroy();
		Camera.remove( stripCam );
	}
}
