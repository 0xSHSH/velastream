# VelaStream Android privacy notes

This private Android edition connects to other devices and outside services. It does not require a VelaStream account. The app does not automatically check for upstream releases.

## Discovery and search

Home and Trending can connect to peers and public signaling relays when the app opens. Peers can receive search terms, activity signals, network addresses, magnet metadata and thumbnails. Searches can also reach external web providers. Use the Library search for local filtering.

Removing a library entry does not recall data shared with peers. Metadata and previews may remain in the local relay cache and be shared again. An optional background relay can keep running outside the app.

## What stays on your phone

Your torrent list, settings, playback positions, downloaded files, caches
(peer addresses, DHT contacts, video previews) are stored on your device. Android's backup
covers only the app's settings file. Uninstalling the app deletes its private
data; files you saved to a shared folder stay where you put them.

## Network connections the app makes

BitTorrent is peer-to-peer. When you add or play a torrent, or seed one:

- **Peers and trackers.** Your IP address and the torrent's info hash are shared
  with the trackers, DHT nodes and peers the app connects to, and the data you
  download and upload is exchanged with those peers. This is how BitTorrent
  works and other people in the swarm can see it.
- **Public tracker list.** Once a day the app downloads a public list of
  trackers from
  `https://raw.githubusercontent.com/ngosang/trackerslist/master/trackers_best.txt`
  (GitHub). The request does not include your torrents. Up to 24 of these
  trackers are added to public torrents (never to private ones).
- **WebRTC.** To connect to browser-based peers, the app asks STUN servers run
  by Google, Twilio and Cloudflare for your public address. They see your IP
  address.
- **Optional Tracker DNS.** By default the app uses your device's system DNS.
  If you choose a custom DNS or DNS-over-HTTPS resolver in Settings, Connections
  (Cloudflare, Google, Quad9, AdGuard, or a custom server), tracker hostnames
  are resolved through that server instead.
- **Seeding.** Seeding is on by default: after a download completes, its pieces
  are uploaded to other peers until a share ratio of 2.0 or 3 hours, only on
  Wi-Fi (or Ethernet). You can adjust or turn it off in Settings, Seeding.

Peer country flags and the peer map use an offline database bundled with the
app (DB-IP Lite); no lookups are sent.

## Permissions

- **Internet and network state:** to download and upload torrent data and pause
  transfers on networks you exclude.
- **Notifications and foreground service:** to show transfer progress and keep
  downloads running while the app is in the background.
- **Files:** only folders you pick in Android's file picker.

## Children

The app is not directed at children.

## Your responsibility

Only download and share content you have the right to.
