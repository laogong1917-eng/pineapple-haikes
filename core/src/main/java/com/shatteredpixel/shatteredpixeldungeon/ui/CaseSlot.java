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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.hextech.CaseRarity;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

//a single square frame in a case-opening strip, showing one item and its rarity colour
public class CaseSlot extends Component {

	public static final int SIZE = 38;
	public static final int ICON_SCALE = 2;

	private static final int BAR_HEIGHT = 4;
	private static final int HIGHLIGHT = 0xFFFFC24A;

	private ColorBlock[] glow; //gold ring, only visible on the winning slot
	private NinePatch frame;
	private ColorBlock bar;
	private ItemSprite sprite;

	private Item item;
	private CaseRarity rarity;
	private boolean highlighted;
	private float pulse;

	//logical position of this slot within the (virtual) strip, used for recycling
	public int index;

	public CaseSlot() {
		super();
		setSize( SIZE, SIZE );
	}

	@Override
	protected void createChildren() {
		glow = new ColorBlock[4];
		for (int i = 0; i < 4; i++) {
			glow[i] = new ColorBlock( 1, 1, 0xFFFFC24A );
			glow[i].visible = false;
			add( glow[i] );
		}

		frame = Chrome.get( Chrome.Type.TOAST_TR );
		add( frame );

		bar = new ColorBlock( SIZE - 6, BAR_HEIGHT, 0xFFFFFFFF );
		add( bar );

		sprite = new ItemSprite();
		sprite.scale.set( ICON_SCALE );
		sprite.visible = false;
		add( sprite );
	}

	@Override
	protected void layout() {
		//2px gold ring around the slot
		glow[0].x = x - 2;
		glow[0].y = y - 2;
		glow[0].size( SIZE + 4, 2 );

		glow[1].x = x - 2;
		glow[1].y = y + SIZE;
		glow[1].size( SIZE + 4, 2 );

		glow[2].x = x - 2;
		glow[2].y = y;
		glow[2].size( 2, SIZE );

		glow[3].x = x + SIZE;
		glow[3].y = y;
		glow[3].size( 2, SIZE );

		frame.x = x;
		frame.y = y;
		frame.size( SIZE, SIZE );

		bar.x = x + 3;
		bar.y = y + SIZE - 2 - BAR_HEIGHT;

		sprite.x = x + (SIZE - sprite.width())/2f;
		sprite.y = y + (SIZE - sprite.height())/2f;
		PixelScene.align( sprite );
	}

	public void item( Item item, CaseRarity rarity ) {
		this.item = item;
		this.rarity = rarity;

		if (item == null) {
			sprite.visible = false;
			bar.visible = false;
			frame.visible = false;
			showGlow( false );
		} else {
			int color = rarity != null ? rarity.color : 0xFFFFFF;

			frame.visible = true;
			frame.hardlight( color );

			sprite.visible = true;
			sprite.view( item );

			bar.visible = true;
			bar.hardlight( color );
		}

		layout();
	}

	public Item item() {
		return item;
	}

	public CaseRarity rarity() {
		return rarity;
	}

	public void highlight( boolean value ) {
		highlighted = value;
		showGlow( value );
		if (value) {
			pulse = 0;
		}
	}

	private void showGlow( boolean value ) {
		for (ColorBlock g : glow) {
			g.visible = value;
			if (value) {
				g.am = 1f;
			}
		}
	}

	@Override
	public void update() {
		super.update();
		if (highlighted) {
			pulse += Game.elapsed * 4f;
			float a = 0.55f + 0.45f * (float)Math.abs( Math.sin( pulse ) );
			for (ColorBlock g : glow) {
				g.am = a;
			}
		}
	}
}
