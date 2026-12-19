# Re-record from the project root: cargo build -p codeplugme-cli && vhs docs/images/demo.tape
# Offline only: shows --help, never touches a radio or serial port.
Output docs/images/demo.gif
Set Shell "bash"
Set FontSize 15
Set Width 1200
Set Height 430
Set Padding 24
Set Theme "Catppuccin Mocha"
Set TypingSpeed 45ms

Hide
Type "source docs/images/demo-setup.sh && PS1='$ ' && clear" Enter
Sleep 1s
Show

Type "codeplugme-cli --help" Sleep 400ms Enter
Sleep 5s
