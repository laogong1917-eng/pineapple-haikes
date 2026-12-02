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
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

//a single square frame in a case-opening strip, showing one item and its rarity colour
public class CaseSlot extends Component {

	public static final int SIZE = 34;
	public static final int ICON_SCALE = 2;

	private static final float TINT_ALPHA = 0.28f;
	private static final int BAR_HEIGHT = 3;

	private NinePatch frame;
	private ColorBlock tint;
	private ColorBlock bar;
	private ItemSprite sprite;

	private Item item;
	private CaseRarity rarity;

	//logical position of this slot within the (virtual) strip, used for recycling
	public int index;

	public CaseSlot() {
		super();
		setSize( SIZE, SIZE );
	}

	@Override
	protected void createChildren() {
		frame = Chrome.get( Chrome.Type.TOAST_TR );
		add( frame );

		tint = new ColorBlock( SIZE - 6, SIZE - 6, 0xFFFFFFFF );
		tint.am = TINT_ALPHA;
		add( tint );

		bar = new ColorBlock( SIZE - 2, BAR_HEIGHT, 0xFFFFFFFF );
		add( bar );

		sprite = new ItemSprite();
		sprite.scale.set( ICON_SCALE );
		sprite.visible = false;
		add( sprite );
	}

	@Override
	protected void layout() {
		frame.x = x;
		frame.y = y;
		frame.size( SIZE, SIZE );

		tint.x = x + 3;
		tint.y = y + 3;

		bar.x = x + 1;
		bar.y = y + SIZE - 1 - BAR_HEIGHT;

		sprite.x = x + (SIZE - sprite.width())/2f;
		sprite.y = y + (SIZE - sprite.height())/2f;
		PixelScene.align( sprite );
	}

	public void item( Item item, CaseRarity rarity ) {
		this.item = item;
		this.rarity = rarity;

		if (item == null) {
			sprite.visible = false;
			tint.visible = false;
			bar.visible = false;
		} else {
			int color = rarity != null ? rarity.color : 0xFFFFFF;

			sprite.visible = true;
			sprite.view( item );

			tint.visible = true;
			tint.hardlight( color );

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
		if (value) {
			frame.tint( 0xFFFF44, 0.35f );
		} else {
			frame.resetColor();
		}
	}
}
