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
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

//a single square frame in a case-opening strip, showing one item
public class CaseSlot extends Component {

	public static final int SIZE = 34;
	public static final int ICON_SCALE = 2;

	private static final int HIGHLIGHT = 0xFFFF44;

	private NinePatch frame;
	private ItemSprite sprite;
	private Item item;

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

		sprite.x = x + (SIZE - sprite.width())/2f;
		sprite.y = y + (SIZE - sprite.height())/2f;
		PixelScene.align( sprite );
	}

	public void item( Item item ) {
		this.item = item;

		if (item == null) {
			sprite.visible = false;
		} else {
			sprite.visible = true;
			sprite.view( item );
		}

		layout();
	}

	public Item item() {
		return item;
	}

	public void highlight( boolean value ) {
		if (value) {
			frame.hardlight( HIGHLIGHT );
		} else {
			frame.resetColor();
		}
	}
}
