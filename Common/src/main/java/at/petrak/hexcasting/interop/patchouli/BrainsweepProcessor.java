package at.petrak.hexcasting.interop.patchouli;

import at.petrak.hexcasting.common.recipe.BrainsweepRecipe;
import at.petrak.hexcasting.common.recipe.HexRecipeStuffRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueOutput;
import org.jetbrains.annotations.Nullable;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

import java.util.List;

public class BrainsweepProcessor implements IComponentProcessor {
	private BrainsweepRecipe recipe;
	@Nullable
	private List<IVariable> exampleEntityList;

	@Override
	public void setup(Level level, IVariableProvider vars) {
		// 书里的 recipe 字段带命名空间（如 hexcasting:brainsweep/directrix_redstone），
		// 不能再用 withDefaultNamespace，否则会拼成 minecraft:hexcasting:... 而报错
		var id = Identifier.tryParse(vars.get("recipe", level.registryAccess()).asString());
		if (id == null) {
			return;
		}

		if (level.recipeAccess() instanceof RecipeManager recman) {
			for (var holder : recman.getRecipes()) {
				if (holder.value() instanceof BrainsweepRecipe recipe && holder.id().identifier().equals(id)) {
					this.recipe = recipe;
					break;
				}
			}
		}
		// 单人游戏里客户端 recipeAccess 只有同步的显示数据，回退到内置服务器的完整配方表
		if (this.recipe == null) {
			this.recipe = PatchouliUtils.getRecipe(HexRecipeStuffRegistry.BRAINSWEEP_TYPE, id);
		}
	}

	@Override
	public IVariable process(Level level, String key) {
    var registries = level.registryAccess();
    if (this.recipe == null) {
        // На выделенном сервере рецепт клиенту недоступен. Для "entity" отдаём запасное
        // существо, иначе Patchouli падает на пустом id и отбрасывает всю книгу.
        if (key.equals("entity")) {
            return IVariable.wrap("minecraft:villager", registries);
        }
        return null;
    }

    switch (key) {
			case "header" -> {
				return IVariable.from(this.recipe.result().getBlock().getName(), registries);
			}
			case "input" -> {
				var inputStacks = this.recipe.blockIn().getDisplayedStacks();
				return IVariable.from(inputStacks.toArray(new ItemStack[0]), registries);
			}
			case "result" -> {
				return IVariable.from(new ItemStack(this.recipe.result().getBlock()), registries);
			}

			case "entity" -> {
				if (this.exampleEntityList == null) {
					var entities = this.recipe.entityIn().exampleEntities(Minecraft.getInstance().level);
					if (entities.isEmpty()) {
						// oh dear
						return null;
					}

					this.exampleEntityList = entities.stream().map(entity -> {
						var bob = new StringBuilder();
						bob.append(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));

						var tag = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
						entity.save(tag);
						bob.append(tag.buildResult().toString());
						return IVariable.wrap(bob.toString(), registries);
					}).toList();
				}

				//return IVariable.wrapList(this.exampleEntityList);
				// patchouli does not currently support cycling entity displays
				// https://github.com/VazkiiMods/Patchouli/issues/852
				return this.exampleEntityList.get(0);
			}
			case "entityTooltip" -> {
				Minecraft mc = Minecraft.getInstance();
				return IVariable.wrapList(this.recipe.entityIn()
					.getTooltip(mc.options.advancedItemTooltips)
					.stream()
					.map(component -> IVariable.from(component, registries))
					.toList(), registries);
			}
			case "mediaCost" -> {
				List<ItemStack> stacks = PatchouliUtils.mediaItems(this.recipe.mediaCost());
				return IVariable.wrapList(stacks.stream()
					.map(stack -> IVariable.from(stack, registries))
					.toList(), registries);
			}
			default -> {
				return null;
			}
		}
	}
}
