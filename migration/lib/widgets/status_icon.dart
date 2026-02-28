import 'package:flutter/material.dart';

class StatusIcon extends StatefulWidget {
  final String estado;
  const StatusIcon({super.key, required this.estado});

  @override
  State<StatusIcon> createState() => _StatusIconState();
}

class _StatusIconState extends State<StatusIcon> with SingleTickerProviderStateMixin {
  late AnimationController _controller;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(vsync: this, duration: const Duration(milliseconds: 800));
    if (widget.estado == 'error' || widget.estado == 'active') _controller.repeat(reverse: true);
  }

  @override
  Widget build(BuildContext context) {
    Color color = Colors.blue;
    if (widget.estado == 'error') color = Colors.red;
    if (widget.estado == 'complete') color = Colors.green;
    if (widget.estado == 'active') color = Colors.amber;

    return FadeTransition(
      opacity: (widget.estado == 'error' || widget.estado == 'active') 
          ? _controller.drive(CurveTween(curve: Curves.easeIn)) 
          : const AlwaysStoppedAnimation(1.0),
      child: Icon(Icons.hub, color: color, size: 32),
    );
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }
}
