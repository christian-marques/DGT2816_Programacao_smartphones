from pathlib import Path
import re, shutil, sys, datetime, xml.etree.ElementTree as ET
HERE = Path(__file__).resolve().parent
root = Path(sys.argv[1] if len(sys.argv)>1 else input('Caminho da pasta DomaAssist: ').strip().strip('"')).resolve()
res = root/'app/src/main/res'
if not (res/'layout/activity_main.xml').is_file():
    sys.exit('Pasta incorreta: app/src/main/res/layout/activity_main.xml nao encontrado.')
backup = root.parent/('DomaAssist_visual_backup_'+datetime.datetime.now().strftime('%Y%m%d_%H%M%S_%f'))
shutil.copytree(res,backup/'res')
print('Backup:',backup)
colors = dict(doma_background='#121212',doma_primary='#90CAF9',doma_text_primary='#FFFFFF',doma_text_secondary='#B0B0B0',doma_blue='#245A91',doma_green='#286B48',doma_red='#A33232',doma_gray='#424242',doma_icon_blue='#90CAF9',doma_icon_green='#81C784',doma_icon_red='#EF5350',doma_icon_orange='#FFB74D',doma_divider='#333333',status_available='#81C784',status_unavailable='#FFB74D')
existing={}
for f in (res/'values').glob('*.xml'):
    for x in ET.parse(f).getroot():
        if x.tag=='color' and x.get('name'):
            existing.setdefault(x.get('name'),[]).append(f.name)
for k,v in existing.items():
    if len(v)>1 and k in colors: print('ATENCAO: cor duplicada, revisar:',k,v)
missing={k:v for k,v in colors.items() if k not in existing}
if missing:
    target=res/'values/doma_visual_colors.xml'
    if target.exists():
        s=target.read_text(encoding='utf-8'); s=s.replace('</resources>', ''.join(f'    <color name="{k}">{v}</color>\n' for k,v in missing.items())+'</resources>'); target.write_text(s,encoding='utf-8')
    else: target.write_text('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'+''.join(f'    <color name="{k}">{v}</color>\n' for k,v in missing.items())+'</resources>\n',encoding='utf-8')
for f in (HERE/'res/drawable').glob('*.xml'):
    shutil.copy2(f,res/'drawable'/f.name)
# compact variants for text headers, preserve the main 24dp icons
for name in ['messages','instructions','speaker','bluetooth']:
    f=res/'drawable'/f'ic_{name}.xml'; s=f.read_text(encoding='utf-8').replace('"24dp"','"16dp"' if name in ['messages','instructions'] else '"12dp"'); (res/'drawable'/f'ic_{name}_small.xml').write_text(s,encoding='utf-8')
buttons={'activity_main':{'buttonMessages':'messages','buttonInstructions':'instructions','buttonAlerts':'warning','buttonSettings':'settings'},'activity_messages':{'buttonListen':'speaker'},'activity_instructions':{'buttonListen':'speaker'},'activity_alerts':{'buttonListen':'speaker'},'activity_settings':{'buttonAudioSettings':'speaker','buttonNotifications':'notification'},'activity_notifications':{'buttonNotifyMessage':'messages','buttonNotifyInstruction':'instructions','buttonNotifyAlert':'warning','buttonReminder':'reminder'},'activity_audio_settings':{'buttonBluetooth':'bluetooth','buttonTestAudio':'speaker'}}
hexnames={v.upper():k for k,v in colors.items() if k.startswith('doma_')}; hexnames['#90CAF9']='doma_primary'; hexnames['#81C784']='doma_icon_green'; hexnames['#FFB74D']='doma_icon_orange'; hexnames['#FFFFFF']='doma_text_primary'; hexnames['#333']='doma_divider'
def attrs(tag,values):
    for key,val in values.items():
        pattern=r'\b'+re.escape(key)+r'\s*=\s*"[^"]*"'
        if re.search(pattern,tag): tag=re.sub(pattern,lambda m:f'{key}="{val}"',tag)
        else: tag=re.sub(r'\s*(/?>)$',lambda m:f'\n        {key}="{val}" '+m.group(1),tag)
    return tag
for name,mapping in buttons.items():
    f=res/'layout'/f'{name}.xml'
    if not f.exists(): print('Layout ausente, ignorado:',f.name); continue
    s=f.read_text(encoding='utf-8'); found=set()
    def patch(m):
        tag=m.group(); mid=re.search(r'android:id="@\+?id/([\w]+)"',tag); id=mid.group(1) if mid else ''
        if id in mapping and 'MaterialButton' in tag:
            found.add(id); tag=attrs(tag,{'app:icon':'@drawable/ic_'+mapping[id],'app:iconSize':'14dp','app:iconPadding':'4dp','app:iconTint':'@color/doma_text_primary','app:iconGravity':'textStart'})
        if name in ['activity_messages','activity_instructions'] and id=='textTitle':
            tag=attrs(tag,{'android:drawableTop':'@drawable/ic_'+name[len('activity_') :]+'_small','android:drawablePadding':'2dp'})
        if name in ['activity_messages','activity_instructions'] and id=='guideTitle':
            tag=attrs(tag,{'app:layout_constraintGuide_percent':'0.10'})
        # preserve compact status rows to avoid wrapping; audio controls already carry icons
        return tag
    s=re.sub(r'<[\w.]+\b[^<>]*>',patch,s)
    s=re.sub(r'"(#[0-9A-Fa-f]{3,6})"',lambda m:'"@color/'+hexnames[m.group(1).upper()]+'"' if m.group(1).upper() in hexnames else m.group(),s)
    ET.fromstring(s); f.write_text(s,encoding='utf-8'); print('Atualizado:',f.name)
    for id in mapping.keys()-found: print('  Botao nao localizado como MaterialButton:',id)
# Ensure adaptive icon launcher resources use our layers; leave manifest untouched.
for f in res.glob('mipmap-anydpi*/ic_launcher*.xml'):
    s=f.read_text(encoding='utf-8')
    if '<adaptive-icon' in s:
        s=re.sub(r'(<background\b[^>]*android:drawable=")[^"]+',r'\g<1>@drawable/ic_launcher_background',s)
        s=re.sub(r'(<foreground\b[^>]*android:drawable=")[^"]+',r'\g<1>@drawable/ic_launcher_foreground',s)
        ET.fromstring(s); f.write_text(s,encoding='utf-8'); print('Launcher:',f.name)
print('Concluido. Compile no Android Studio e confira os layouts. Nenhum arquivo Java alterado.')
