package com.gametechbc.traveloptics.item.lore;

import com.gametechbc.spelllib.init.GSLGUIColorThemes;
import com.gametechbc.spelllib.item.AbstractLoreItem;
import com.gametechbc.spelllib.item.AbstractLoreItem.LoreCredits;
import com.gametechbc.spelllib.item.AbstractLoreItem.LorePages;
import com.gametechbc.spelllib.utils.GUIColorBuilder;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;

public class AncientExperimentLoreScrollItem extends AbstractLoreItem {
   public AncientExperimentLoreScrollItem() {
      super(new Properties().stacksTo(1).rarity(TravelopticsItems.RARITY_MONSTROUS).fireResistant());
   }

   public String getLoreTitle(ItemStack stack) {
      return "Bio-Magical Synthetic Life";
   }

   public String getLoreSubtitle(ItemStack stack) {
      return "Project Designation: BMSL-01";
   }

   public LorePages getLorePages(ItemStack stack) {
      return LorePages.builder()
         .page(
            new String[]{
               "Objective: Create a self-sustaining organism that can copy real biological functions using synthetic structure.",
               "By combining bio-alchemy and controlled mana flow, we aim to make life that isn’t born, but built.",
               "Goal: To see if an artificial being can think, grow, and react like a natural one."
            }
         )
         .page(
            new String[]{
               "Growth rate was much faster than predicted. Subject showed strong environmental adaptation and some behavior patterns that weren’t coded in.",
               "Energy activity was rhythmic, like breathing. It seemed to balance itself without direct control.",
               "Elemental mix stayed stable until outside mana levels shifted.",
               "After that, surrounding energy began to fluctuate by itself.",
               "Dr. Valen suggested the subject might be reacting to us, but we don’t have any proof of awareness."
            }
         )
         .page(
            new String[]{
               "Incident Log #17-B:",
               "Subject started releasing bursts of different elemental energy almost at the same time.",
               "Temperature rose sharply, condensation formed on every surface, and organic tissue spread over the containment walls.",
               "Containment systems couldn’t match the changes happening inside. Trying to rebalance only made things worse. Energy readings showed constant internal conflict.",
               "Lead Researcher Devyn changed project status from 'stable' to 'critical.'"
            }
         )
         .page(
            new String[]{
               "Final Log Entry:",
               "Subject moved to Isolation Chamber 02 after system failure. Testing and observation are now stopped.",
               "Termination attempts failed. The elemental core inside it can’t be destroyed with any known equipment.",
               "Request for magical disposal denied - no qualified mage staff left in the facility.",
               "Decision made to seal the project and move it away from populated areas."
            }
         )
         .page(
            new String[]{
               "Personal Note – Devyn:",
               "We are transporting 'Model One' to the old cave network beyond the research perimeter.",
               "If left alone, the natural mana flow there should slow its activity until it fades completely.",
               "No one here wants to admit it, but we’ve lost control. It’s not something we can fix with science anymore."
            }
         )
         .build();
   }

   public LoreCredits getLoreCredits(ItemStack stack) {
      return LoreCredits.builder().documentName("BMSL-01 Research Report").loreAuthor("Devyn").originalAuthor("GameTechBC").writtenDate("Year 1498").build();
   }

   public GUIColorBuilder getColorSet() {
      return GSLGUIColorThemes.FIRE;
   }

   public int getFirstWordMargin() {
      return 16;
   }
}
