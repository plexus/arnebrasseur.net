---
date: 2026-12-18
title: My 2026 In Open Source 
---

_Update 2026-12-19: Added Corgi Emacs section_

After a decade and a half I still find great joy in creating and maintaining
open source software. Away from everyday commercial logic, I can focus on pure
technical excellency. Let the ideas and the projects speak for themselves.

But being an effective FOSS maintainers also means advocacy, it means being a
salesman, so that your projects and ideas can find their audience. The people
who resonate with your approach to software. It's a role I sometimes neglect.
Most of this year's 33 library releases never got a release announcement. I
merge a PR, fix an issue, or add a feature, run `bin/proj release`, and move on
with my day. But with the end of the year approaching, I figured it's a good
time to do a recap of what I've been working on the last twelve months.

## About me

Hi, I'm [Arne](/), aka [@plexus](https://toot.cat/@plexus). I'm most well known in the Clojure community, for creating the
[Kaocha](https://github.com/lambdaisland/kaocha) test runner, organising [Heart of Clojure](https://heartconf.eu), running the
[ClojureVerse](https://clojureverse.org/) forum, and a smorgasboard of [conference talks](/speaking.html). Before discovering 
Clojure I was active in the Ruby community.

I ran my own Clojure-focused consultancy for 7 years, now I'm [exploring new opportunities](/work-with-me.html). 
You can [sign up for my newsletter](/newsletter.html) or [support my work](/support.html) directly.

## Applications

To start with something tangible, let's first cover the self-hosted applications
I worked on this year. 

### Compass

[Compass](https://github.com/lambdaisland/compass) is an application we
originally developed for Heart of Clojure 2024. It's a conference companion app,
especially well suited for events which encourage the attendees to set up their
own fringe activities.

![Compass screenshot](/images/compass_screenshot.png)

This year Compass was used for the first time for a different event, the
Clojure/Conj conference organised by Nubank. Nubank funded the development of a
live stream feature, so remote attendees can attend the sessions directly in
Compass.

Having remote attendees meant people were now split across time zones. This
caused some confusion, as the app presents all session times in the event's time
zone, a design decision which made sense for an in-person conference. To fix
that I added a toggle to switch between event time and the local browser's time
zone.

The event was also a good opportunity for me to further improve Compass. I added
utility code to pull in the schedule from Sessionize, improved the UX of the
profile/contacts feature, expanded the documentation to make it easier for
people to host their own instance, added the ability to configure an override
stylesheet, and generally cleaned up and modernised the code base.

In 2027 Compass will be used again, both for [HeartConf](https://heartconf.eu)
and for Clojure/Conj, which will be a good opportunity to improve it further!

### Clojurians-log-v2

The main place where Clojure programmers hang out online is [Clojurians
Slack](https://clojurians.net/). It's not an ideal situation, as it means a lot
of knowledge is tied up in the walled garden of a VC-backed startup. Slack does
grant the community access to their "Pro" plan, so the full history remains
accessible in Slack, but this hasn't always been the case, and it's a privelege
that can easily be revoked (and has been occasionally, in the past).

So the community maintains [an independent archive](https://clojurians-log.clojureverse.org/), 
and I've been the main steward of that archiving effort since 2015. In 2017 I replaced
the original pile of scripts with an app built with Clojure and Datomic. This made it
easy for people in the community to contribute, but made it tricky to host it on a budget,
as Datomic can be quite resource hungry.

In 2021 my long time _compagnon de route_ [Mitesh Shah
(@oxalorg)](https://oxal.org/) built a replacement based on PostgreSQL, which is
arguably a better fit for this use case, but never got around to fully finishing
it.

Which brings us to 2026. Changes on Slack's side broke our ingestion, so the
archive was no longer getting updates, and with my consultancy Gaiwan shutting
down clojurians-log needed to move over to new infrastructure.

So over the course of two months I got the new codebase to be production ready,
rebuilt the ingestion pipeline, and set up a new machine. There's still room for
improvement, and I certainly still hope to revisit this project, but for now I'm
happy we have a working archive again. Twelve years and counting! It's a sprint,
not a marathon.

### Filebak

[Filebak](/projects/filebak.html) is a minimal self-hosted file sharing app. You
upload files, they show up in a list available for download, and after a set
amount of time they are automatically deleted again. I created it for use at
CoderDojo workshops, but use it myself regularly now for transferring files
between machines.

This year saw some small quality of life improvements, a fix in the http basic
auth handling, and a refresh of the look and feel. 

### HeartDesk

This one is still in stealth mode, and may end up being more of a research
experiment, but it's something I've been working on on-and-off since September.

As part of conference organising, we tend to set up a few shared inboxes like
`orga@`, `speakers@`, `sponsors@`, etc. These are managed by multiple people,
with some overlap between them. They also end up getting fairly complicated
message chains, with long reply chains, multiple people getting cc'd, and
similar looking messages going out to multiple individuals (e.g. to all
speakers).

Much of the work of organising is following up on everything that lands in these
email inboxes, having a set of spreadsheets at the ready to know the state of
play, and keeping these spreadsheets up to date.

The biggest risk is for something important to fall through the cracks. A
speaker asks a question about hotel and travel arrangements, but it's in an
existing thread where a reply to something else comes in at the same time, and
the questions are now marked as read and hidden in a thread.

We also want to make sure people have all relevant context at the ready. Someone
from a sponsoring company contacts us, which sponsor package do they have? Do
they have a spot reserved in the venue?

This last bit is typically solved by CRM software, and I've been evaluating open
source CRM offerings, but so far haven't found much that I think really is the
right fit. I'm continuing to look.

The bigger issue however is the email. Email UX has not seen much innovation in
the last decade or two, I think there's room for improvement. Email is also
_very_ gnarly to deal with.

At this point I have a frontend for configuring an email account, and IMAP
support to sync messages, with basic rendering, and gradually it is dawning on
me how much is involved in creating an email client, let alone one that rises
above the average. To be continued.

## Opus

Over half of the Clojure releases I put out this year are for
[Launchpad](https://github.com/lambdaisland/launchpad),
[CLI](https://github.com/lambdaisland/cli),
[Config](https://github.com/lambdaisland/config), and
[Makina](https://github.com/lambdaisland/makina).

These are each projects with a specific focus. 

- CLI: command line argument handling
- Config: configuration/environment handling
- Makina: application/system lifecycle handling
- Launchpad: dev process and REPL launcher

Together they form an application harness I think of as "Opus". I have
unfinished `opus-cli` and `opus-template` repos sitting on my hard drive, which
provide a more one-stop-shop experience. A project template, with strong
conventions, and some additional dev tooling around it.

But until that's ready for prime time you have to mix the batter and bake the
cake yourself. So what's happened with the Opus ingredients this years?

Launchpad, while officially still marked as alpha, has been quite stable for
some years now, and will likely drop the alpha suffix on its next release. This
year was mostly dealing with upstream changes. We replaced `tools.deps.alpha`
with `tools.deps`, a change which also affected
[lambdaisland/classpath](https://github.com/lambdaisland/classpath). A change in
nREPL broke dependency hot-reloading, for which I [submitted a
patch](https://github.com/nrepl/nrepl/pull/464).

Jordan Biskerov helped with the tools.deps migration, and Ovi Stoica submitted a
fix for shadow-cljs support in monorepo projects.

Lambdaisland/CLI saw four releases, each small fixes for specific edge cases. I did a talk
about lambdaisland/cli at Nubank's Clojure Guild ([video](
https://www.youtube.com/watch?v=SqoFY0bQJDQ&t=368s&pp=ygURYXJuZSBicmFzc2V1ciBjbGk%3D)),
and at Babashka Conf
([video](https://www.youtube.com/watch?v=JQiBAYjG9_8&t=435s&pp=ygURYXJuZSBicmFzc2V1ciBjbGk%3D)).

Lambdaisland/config's main addition this year was Systemd credential support.
I've been increasingly leaning into Systemd's capabilities for running my
Clojure applications in production. `systemd-creds` gives you a way to save
credentials in an encrypted form, using a TPM if available, and selectively
making them available to processes at runtime through private mounts.

Makina was one of the big Lambdaisland releases of 2025, a system lifecycle
manager inspired by Integrant and the likes. I wrote about it more [in this Open
Source Diary post](https://arnebrasseur.net/2025-02-06-open-source-diary.html).
I've been using it on almost every project since then, with very little issue.
This year just saw a single bugfix release.

### Dbus-client

Last year I started working on a pure-Clojure, bb-compatible [DBus
library](https://github.com/lambdaisland/dbus-client). DBus is a interprocess
communication (IPC) mechanism that is used heavily on Linux, both for various
desktop integrations, and for lower level system integrations.

It's a fairly low-level binary protocol, meant to be resource and bandwidth
efficient, with its own data marshalling format, making it non-trivial to
implement correctly, and people are generally advised to use the official SDKs
and libraries. Unfortunately no Clojure SDK exists, and the Java version relies
on runtime inspection of classes, making it a no-go to use from Clojure.

So I set out to create an implementation from scratch, after all, all you really
need is UNIX socket. Last year I was mostly there, but ran into random
disconnects. Clearly I was still doing something wrong. This year I dug a little
deeper, ironed out the kinks in the serialisation logic, and added convenience
wrappers for some of the default interfaces.

It reminds me a bit of when I wrote the [Clojure/EDN
parser](https://github.com/clojure-emacs/parseclj) for Emacs Lisp. It took a few
years for people to really discover it, but eventually we saw some cool use
cases. I think dbus-client might be similar, I'm curious to see what people do
with it. Especially the babashka scriptability is I think a killer feature.

### Corgi Emacs

[Corgi](https://github.com/corgi-emacs/corgi) is a set of Emacs packages that
together make up a complete Emacs config. You can pull in the whole set, or
mix-and-match. It's Spacemacs-like in feel (so Evil-based, vim-style). It's
tries to be lightweight and modern, generally preferring built-in functionality
over third party packages, it has a unique keybinding customisation layer, and
it has great support for Clojure and other LISPs.

I created Corgi in 2020 after growing frustrated with Spacemacs, and it's been
my daily driver ever since. It has a small but dedicated user base. The first
few years I would typically hack on Corgi during the end of year break, but it
had been a while. In September I started giving Corgi it's first major update in
a while.

The biggest change is that you now get a choice between which completion UI to
use. Corgi was still using an Ivy-based stack, based on Ivy and Counsel. There
are better alternatives now, so instead we provide `corgi-completion-ui-native`,
which uses built-ins available in modern Emacs 29/30+ (`fido-vertical-mode`,
`completion-preview-mode`, `project.el`), and `corgi-completion-ui-vertico`,
using Vertico/Consult/Corfu/Orderless/Marginalia/Embark/Cape, which are
considered the best-in-class third party alternatives.

`corgi-evil-colorize-modeline` has been extracted to a separate package and
fixed, this changes the color of the entire modeline based on your Evil editing
mode.

I added `corgi-web` as a new meta-package, which pulls in modes and setup for
people working with web technologies. Treesitter-based mode for JS, Markdown,
and YAML, web-mode, rainbow-mode for CSS colors, and a bunch of file extension
associations which aren't set up by default (like `.tsx` or `.mjs`).

At this point I think Corgi is in good shape again, and my future efforts will
be more focused on documentation and advocacy.

### Leftovers and Loose Ends

[garden-watcher](https://github.com/lambdaisland/garden-watcher),
[deep-diff2](https://github.com/lambdaisland/deep-diff2),
[glogi](https://github.com/lambdaisland/glogi), and
[kaocha-cljs](https://github.com/lambdaisland/kaocha-cljs) all saw maintenance
releases to deal with upstream changes or address small issues.

There are always also some loose ends, experiments and research projects which
didn't really make it to release, but which may continue in the future, or
inform future work.

In the run-up to Clojure/Conj I started working on a application launcher for
blue-green deployments (codename: Cyan). Something that integrates with git (or
potentially other ways of delivering code, like maven or docker), and systemd,
to provide reliable zero-downtime deployments and rollbacks. A design goal was
to have this as a single binary that can easily be copied onto a machine.

I first set out to do this in Clojure with Graal Native Image, this did result
in a new release of my own native image wrapper,
[lambdaisland/clj.native-image](https://github.com/lambdaisland/clj.native-image),
even though I did not continue down that path. Native Image isn't all roses,
especially dealing with Java classes, slow compile time, and big binaries.

Next I considered [Jolt](https://github.com/jolt-lang/jolt), a Clojure
implementation on top of Chez Scheme, but got stuck on the DBus part. The
project is also a bit too AI friendly for my tastes.

Eventually I went with Janet, and got a good part of the way there, but I didn't
finish in time to use the project for running Compass for the Conj, and the
project got put on ice. I'm also not 100% set on Janet yet, it's a cool project
but coming from Clojure you do miss a lot of conveniences.

## Paths not Taken

One of my big open source achievements last year was the
[Oak](https://github.com/lambdaisland/Oak) identity provider. The year before I
still put a lot of time into [Piglet](https://github.com/piglet-lang/piglet), a
Clojure-like LISP written in ES6.

They're both projects that I think have great potential, but they are also big
and ambitious, and they both face steep competition. It would likely take
hundreds to thousands of hours of dev and advocacy work to get some real
momentum, which is hard for me to justify right now.

I'd love to give Piglet a ClojureScript compiler frontend. Having a full
Clojure-like dynamic runtime and compiler that boots instantly, on top of any JS
runtime (Node, browser, etc), is really a game changer in terms of dev
experience. I started looking into it, and tried but failed to get funding for
that earlier this year, but it's still something I might revisit.

While looking into creating a ClojureScript compiler frontend, I did release
[lambdaisland/ring-node-adapter](https://github.com/lambdaisland/ring-node-adapter),
as the first corner stone of a potential backend stack.

## Thank You!

Since 2020 many of you have supported lambdaisland [through
OpenCollective](https://opencollective.com/lambda-island). In previous years I
only ever used the money that accrued there to pay other contributors. This year
was the first year I took some money out for myself, as it was otherwise a
somewhat lean year.

Many thanks to the companies, organisations, and individuals who have supported
and funded my work over the years. I also want to thank everyone who ever filed
a bug report, submitted a patch, or recommended my work to a friend. An
endorsement from someone else has ten times the impact of me standing on my
soapbox!

Here's to a great, free, and open source 2027!
