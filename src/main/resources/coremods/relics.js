// Forge names event wrappers after the nested class, omitting the enclosing item or effect.
// Rename one subscriber in each colliding pair before Forge registers the listeners.
function initializeCoreMod() {
    return {
        iceBreaker: renameSubscriber(
            'it.hurts.sskirillss.relics.items.relics.feet.IceBreakerItem$Events',
            'onLivingSlipping', 'onIceBreakerSlipping',
            '(Lit/hurts/sskirillss/relics/api/events/common/LivingSlippingEvent;)V'
        ),
        stun: renameSubscriber(
            'it.hurts.sskirillss.relics.effects.StunEffect$ClientEvents',
            'onEntityRender', 'onStunRender',
            '(Lnet/minecraftforge/client/event/RenderLivingEvent$Pre;)V'
        )
    };
}

function renameSubscriber(className, oldName, newName, descriptor) {
    return {
        target: { type: 'CLASS', name: className },
        transformer: function (node) {
            for (var i = 0; i < node.methods.size(); i++) {
                var method = node.methods.get(i);
                if (method.name === oldName && method.desc === descriptor) {
                    method.name = newName;
                    break;
                }
            }
            return node;
        }
    };
}
