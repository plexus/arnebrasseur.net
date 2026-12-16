---
title: Filebak
---

Filebak is a minimal file sharing web application, originally developed for use
at [CoderDojo](https://en.wikipedia.org/wiki/CoderDojo) workshops, in Aarschot,
Belgium.

Uploaded files are available for download for a limited amount of time (the
default is half an hour), before they are permanently deleted. Filebak
optionally supports HTTP basic authentication.

At the end of each workshops the kids get a chance to show-off their creations,
which means copying their scratch projects to the instructor's laptop, so we can
show them on the projector. We originally did this by passing a thumb drive
around, but this was often a hassle, with drives going missing or
malfunctioning, so over a weekend I created the first version of Filebak.

Filebak is available as a container image. You can easily try it out yourself
with Podman or Docker.

```
podman run -p 1234:1234 docker.io/lambdaisland/filebak:latest --port 1234 --expiration-time 3600 
```

And then open your browser at `http://localhost:1234`

![Filebak screenshot](/images/filebak_screenshot.png)

Filebak is especially light on the frontend, its only JavaScript dependency is
[htmx](https://htmx.org/) (47kB before compression), meaning it functions great
on older devices or limited browsers. I regularly use it to transfer ebooks to
my ancient e-reader.

The name is a bit of wordplay. "Bak" in dutch means crate, and "vuilbak" (sounds
like "filebak") means trash bin, so it's a crate for your files, but it also
regularly gets emptied.

## Links

* [Source repository](https://codeberg.org/lambdaisland/filebak)
