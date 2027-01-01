package nl.ulso.vmc.tweevv.volunteers;

import java.util.stream.Stream;

interface ContactRepository
{
    Stream<Contact> contacts();
}
