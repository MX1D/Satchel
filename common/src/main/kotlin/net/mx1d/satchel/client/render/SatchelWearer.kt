package net.mx1d.satchel.client.render

import net.mx1d.satchel.worn.SatchelLook

// added to the player render state by a mixin
interface SatchelWearer {
    var satchelLook: SatchelLook?
}
