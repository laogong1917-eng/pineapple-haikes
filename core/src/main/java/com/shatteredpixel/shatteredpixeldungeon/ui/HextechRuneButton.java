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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hextech.HextechRune;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;

//a talent-style icon button for a hextech rune
public class HextechRuneButton extends Button {

	public static final int WIDTH = 20;
	public static final int HEIGHT = 26;

	private final HextechRune rune;
	private final int tier;
	private final boolean available;
	private final Runnable onChanged;

	private Image bg;
	private TalentIcon icon;
	private ColorBlock rarityBar;

	public HextechRuneButton( HextechRune rune, int tier, boolean available, Runnable onChanged ) {
		super();
		hotArea.blockLevel = PointerArea.NEVER_BLOCK;

		this.rune = rune;
		this.tier = tier;
		this.available = available;
		this.onChanged = onChanged;

		bg.frame( 0, 0, WIDTH, HEIGHT );

		icon = new TalentIcon( rune.icon );
		add( icon );

		rarityBar.hardlight( rune.rarity.color );

		if (!available) {
			icon.alpha( 0.35f );
			rarityBar.alpha( 0.35f );
		}
	}

	@Override
	protected void createChildren() {
		super.createChildren();

		bg = new Image( Assets.Interfaces.TALENT_BUTTON );
		add( bg );

		rarityBar = new ColorBlock( WIDTH - 4, 3, 0xFFFFFFFF );
		add( rarityBar );
	}

	@Override
	protected void layout() {
		width = WIDTH;
		height = HEIGHT;

		super.layout();

		bg.x = x;
		bg.y = y;

		rarityBar.x = x + 2;
		rarityBar.y = y + HEIGHT - 4;

		icon.x = x + 2;
		icon.y = y + 2;
		PixelScene.align( icon );
	}

	@Override
	protected void onClick() {
		super.onClick();

		if (!available || Dungeon.hero == null) {
			return;
		}

		GameScene.show( new WndOptions(
				Messages.get( HextechRuneButton.class, "title" ),
				Messages.get( HextechRuneButton.class, "desc",
						rune.title(), rune.rarity.title(), rune.desc() ),
				Messages.get( HextechRuneButton.class, "yes" ),
				Messages.get( HextechRuneButton.class, "no" ) ) {
			@Override
			protected void onSelect( int index ) {
				super.onSelect( index );
				if (index == 0 && Dungeon.hero != null && Dungeon.hero.talentPointsAvailable( tier ) > 0) {
					Dungeon.hero.applyRune( rune, tier );
					onChanged.run();
				}
			}
		} );
	}
}
