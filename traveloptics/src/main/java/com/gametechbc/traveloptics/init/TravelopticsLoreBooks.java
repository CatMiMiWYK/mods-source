package com.gametechbc.traveloptics.init;

import com.gametechbc.traveloptics.util.TOItemData;

import net.minecraft.core.RegistryAccess;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TravelopticsLoreBooks {
   private static final List<TravelopticsLoreBooks.LoreBook> BOOKS = new ArrayList<>();
   public static final TravelopticsLoreBooks.LoreBook THE_SUNKEN_FATE = book(
      "The Sunken Fate",
      "Aquamancer",
      "Day??",
      "The water calls to me. It bends to my will, yet each spell takes a piece of me I cannot reclain. My skin is changing, pale and slick like the creatures of the abyss. My hand, once stready now tremble with an unfamiliar strenght that doesn't feel my own.",
      "I've seen them before -- the Deeplings, lurking in the sunken ruins, their forms cloaked in the deep hues of the abyss. They move with purpose, as though driven by something unseen. \n\nSomeone unseen!",
      "Who are they, or what is it, that commands them? I cannot say. But I know they use the same magic that now courses through my veins. The way they channel the water, bend it to their will -- it is too familiar. Too much like my own.\n\nWere they like me once? Human?",
      "I try to stop!\nI try to resist!\n\nBut the water -- my water -- is part of me now.\n\nWithout it, I am nothing.\n\nWith it, I am doomed.",
      "I don't know how much longer I can write. But if you find this... know that the price of power it steep.\n.\n.\n.\n.\n\nThe Abyss always takes what it is owed. \n\n         - Aquamancer"
   );
   public static final TravelopticsLoreBooks.LoreBook REALITY = book(
      "Reality",
      "Unknown Mage",
      "The world was changing. Machines, steam, metal—people believed that was the future. They laughed at magic, called it a child's story. But I knew better. I swore I would prove them wrong."
   );
   public static final TravelopticsLoreBooks.LoreBook REGRET = book(
      "Regret",
      "Unknown Mage",
      "No one ever showed me her body. No one ever told me she was gone. I know she is out there, somewhere. And if I have to tear the End apart to find her, I will..."
   );
   public static final TravelopticsLoreBooks.LoreBook LOST_ONE = book(
      "Lost One",
      "???",
      "She was taken. Lost to the End by something I couldn't name. No sign, no warning, no clue - just silence. Whatever it was, it left nothing behind but questions.\n\n"
   );
   public static final TravelopticsLoreBooks.LoreBook THE_BARRIER = book(
      "The Barrier",
      "????",
      "The problem was... the End was sealed. I could feel her presence somewhere far beyond the main island. But to reach her, I had to cross something most people didn't even know existed.\n\nA Barrier...",
      "IT wasn't made by the Ender Dragon, but it's presence kept it in place.\n\nOther's might have for the obvious answer - kill the dragon. Force the way open.\n\n\nBut not me...",
      "I don't hurt things that don't hurt me. The dragon had never attacked me.\nIt was just there. Guarding its home...\n\nAnd maybe I understood that a little too well."
   );
   public static final TravelopticsLoreBooks.LoreBook THE_OTHER_WAY = book(
      "The Other Way",
      "?????",
      "The barrier was made from old, raw power - something that couldn't be broken by force alone. I needed to overthink it.\n\nSo I studied. I let go of everything else. Spent YEARS pushing past every limit anyone ever told me existed.",
      "I was no longer \"just\" a mage. \n\nI am now a man ready to tear the stars apart just to reach her again."
   );
   public static final TravelopticsLoreBooks.LoreBook HOPE_UNMADE = book(
      "Hope Unmade",
      "??????",
      "And eventually I did it.\n\nThe barrier shattered. And just for a second - I let myself believe I have won.",
      "\n\n\n\n\n\nBut I was wrong...",
      "I think I cannot continue this journal anym......"
   );
   public static final TravelopticsLoreBooks.LoreBook JOURNAL_ONE = book(
      "Journal #1",
      "GameTechBC",
      "I found him in the void.\nAt first, I thought it was a statue - suspended in place, unmoving, almost lost to time. But the closer I got, the more certain I became: this wasn't a statue. It was a body locked in stasis, frozen between worlds...but still alive.\n\nSomehow...",
      "Not alive in the way most would recognize. I don't think he can speak. Maybe not even move. But I felt his presence. Like he was watching. Listening. Trapped just behind the veil of this world. There were journals near him, when I arrived. A few had already begun drifting into the void.",
      "But some remained. Enough to piece together the truth.\n\n\n\n\n---->",
      "HE had broken the barrier.\nYou probably know the one I mean. It wasn't a wall built by hands. IT was part of the dimension itself. Most never saw it. Fewer still understand what it was. And...\n\nAnyone who touches it unprepared would vanish in an instant.",
      "That's what I believe happened to him. He didn't die, exactly.\nBut his body, his soul... caught somewhere between 'here and not.'"
   );
   public static final TravelopticsLoreBooks.LoreBook JOURNAL_TWO = book(
      "Journal #2",
      "GameTechBC",
      "The journals say he was looking for someone. Someone he lost. Someone who meant everything. And to find her, he walked a path no one else dared.\n\n\"Breaking the barrier without hurting the creature in it's center wasn't so easy.\"",
      "That line stuck with me. He did it without violence. Without killing. That alone is something worth remembering.\n\nBut grief... Grief often blinds us.",
      "There were things he didn't account for. Fundamental truths buried deep beneath the laws of this dimension. Things I won't write down here. If that knowledge ever ender up in the wrong hands, none of us would be safe.\n\n-- Definitely not because I'm lazy.",
      "I'm not a mage. Not really. I just make some spells staying in the void here as my hobby. But I know enough to say this: what he did was near impossible.\n\nAnd he did it anyway. ",
      "So, we built this place around him. A structure to keep his form safe. To wait - just in case someone more capable than me comes along. Someone who might be able to pull him back."
   );
   public static final TravelopticsLoreBooks.LoreBook JOURNAL_THREE = book(
      "Journal #3",
      "GameTechBC",
      "I call him...\n\nHe who gave up being, to keep a promise.",
      "IF you're reading this, and you are that someone, look for a weird spike on a pedestal.\nIt's not ordinary. If you're worthy enough, you can use that to save him from the stasis. But understand what that means.",
      "You won't be waking him.\n\nYou'll be setting him free - by ending what remains of him here.\n\nWhatever left of his body can't hold on much longer.\n\nThat magic.. that stasis.. it's not life.",
      "It's a prison made of everything he lost.\n\n\nIt's not saving him  for us. Maybe it's just something we can do for him - so he can rest easier. Closer to the one he lost.",
      "\n\n\nWhatever you decide - do it for the right reasons. Not glory. Not power. But for the quiet, unseen stories that still deserve an ending..."
   );

   public static List<TravelopticsLoreBooks.LoreBook> all() {
      return Collections.unmodifiableList(BOOKS);
   }

   private static TravelopticsLoreBooks.LoreBook book(String title, String author, String... pages) {
      TravelopticsLoreBooks.LoreBook entry = new TravelopticsLoreBooks.LoreBook(title, author, List.of(pages));
      BOOKS.add(entry);
      return entry;
   }

   public static record LoreBook(String title, String author, List<String> pages) {
      public ItemStack createStack() {
         ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
         List<net.minecraft.server.network.Filterable<Component>> pageList = this.pages
            .stream()
            .map(page -> net.minecraft.server.network.Filterable.<Component>passThrough(Component.literal(page)))
            .toList();
         stack.set(
            net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT,
            new net.minecraft.world.item.component.WrittenBookContent(
               net.minecraft.server.network.Filterable.passThrough(this.title), this.author, 0, pageList, true
            )
         );
         return stack;
      }
   }
}
